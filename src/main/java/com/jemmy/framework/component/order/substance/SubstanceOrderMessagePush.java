package com.jemmy.framework.component.order.substance;

import com.jemmy.framework.component.json.JemmyJson;
import com.jemmy.framework.component.message.Message;
import com.jemmy.framework.component.order.OrderConfig;
import com.jemmy.framework.utils.ClassUtils;
import com.jemmy.framework.utils.request.Request;
import com.jemmy.framework.utils.request.RequestResult;
import com.jemmy.shop.config.FunctionModule;
import com.jemmy.shop.order.GoodsItem;
import com.jemmy.shop.order.GoodsOrder;
import jakarta.mail.internet.MimeMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class SubstanceOrderMessagePush {

    @Autowired
    private JavaMailSender javaMailSender;

    @Value("${spring.mail.username}")
    private String emailFrom;

    public void push(SubstanceOrder<?> order, String content) {
        if (ClassUtils.isExist(OrderConfig.orderWeMessage)) {
            pushToWe(order, content);
        }

        if (ClassUtils.isExist(OrderConfig.orderFsMessage)) {
            pushToFs(order, content);
        }

        if (ClassUtils.isExist(OrderConfig.orderDdMessage)) {
            pushToDd(order, content);
        }

        if (ClassUtils.isExist(OrderConfig.orderEmailMessage)) {
            pushToEmail(order, content);
        }
    }

    private void pushToEmail(SubstanceOrder<?> order, String content) {
        try {
            //创建一个SimpleMailMessage对象
            MimeMessage mimeMessage = javaMailSender.createMimeMessage();
            //需要创建一个MimeMessageHelper对象，相关参数和简单邮件类似
            MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, true);
            // 设置邮件主题
            helper.setSubject("您有新的订单，请及时处理");
            // 设置邮件发送者
            helper.setFrom(emailFrom, "订单机器人助手");
            // 设置邮件接收者
            helper.setTo(OrderConfig.orderEmailMessage);
            // 设置邮件发送日期
            helper.setSentDate(new Date());
            // 设置邮件的正文
            helper.setText(getContent(order, content, "email"), true);
            // 发送邮件
            javaMailSender.send(mimeMessage);
        } catch (Exception e) {
            Message.error("订单消息推送电子邮件失败", e.getMessage());
        }
    }

    /**
     * 推送订单到钉钉群机器人
     */
    private void pushToDd(SubstanceOrder<?> order, String content) {
        // 构造消息 payload，参照钉钉机器人接口文档
        Map<String, Object> payload = new HashMap<>();
        payload.put("msgtype", "markdown");
        Map<String, String> markdown = new HashMap<>();
        markdown.put("title", "您有新的订单，请及时处理");
        markdown.put("text", getContent(order, content,"dd"));
        payload.put("markdown", markdown);

        // 若有需要，可以通过 at 结构 @ 某些成员，目前配置为空
        Map<String, Object> atMap = new HashMap<>();
        atMap.put("atMobiles", new ArrayList<>());
        atMap.put("isAtAll", false);
        payload.put("at", atMap);

        RequestResult result = Request.of().post(OrderConfig.orderDdMessage, payload);

        if (result.isBlank()) {
            Message.error("钉钉机器人消息发送失败", result.getMessage());
        }
    }

    /**
     * 推送订单到飞书群机器人
     */
    private void pushToFs(SubstanceOrder<?> order, String content) {
        JemmyJson card = new JemmyJson();
        card.put("msg_type", "interactive");

        JemmyJson item = new JemmyJson();
        item.put("config", new JemmyJson()
                .fluentPut("wide_screen_mode", true)
                .fluentPut("enable_forward", true));

        // 卡片头部
        JemmyJson header = new JemmyJson();
        header.put("title", new JemmyJson()
                .fluentPut("tag", "plain_text")
                .fluentPut("content", "💰 新订单通知"));
        item.put("header", header);

        JemmyJson columnSet = new JemmyJson().fluentPut("tag", "column_set");

        JemmyJson col1 = new JemmyJson()
                .fluentPut("tag", "column")
                .fluentPut("width", "weighted")
                .fluentPut("weight", 1)
                .fluentPut("elements", new JemmyJson[]{
                        new JemmyJson().fluentPut("tag", "markdown")
                                .fluentPut("content", String.format(
                                "**📦 订单信息**\n" +
                                        "- 订单编号：%s\n" +
                                        "- 金额：%s\n",
                                order.getOrderNumber(), order.getFullPrice()))
                });

        JemmyJson col2 = new JemmyJson()
                .fluentPut("tag", "column")
                .fluentPut("width", "weighted")
                .fluentPut("weight", 1)
                .fluentPut("elements", new JemmyJson[]{
                        new JemmyJson().fluentPut("tag", "markdown")
                                .fluentPut("content", String.format(
                                "**👤 收货信息**\n" +
                                        "- 姓名：%s\n" +
                                        "- 电话：%s\n" +
                                        "- 地址：%s",
                                order.getAddress().getName(), order.getAddress().getPhone(), order.getAddress().getFullAddress()))
                });

        columnSet.put("columns", new JemmyJson[]{col1, col2});

        JemmyJson goodsList = new JemmyJson()
                .fluentPut("tag", "div")
                .fluentPut("text", new JemmyJson()
                        .fluentPut("tag", "lark_md")
                        .fluentPut("content", "⏳ **商品明细**" + content.replaceAll("\n", n("fs"))));

        // 主体内容
        JemmyJson[] elements = new JemmyJson[]{
                columnSet,
                goodsList,
        };

        item.put("elements", elements);

        card.put("card", item);

        RequestResult result = Request.of().post(OrderConfig.orderFsMessage, card);

        if (result.isBlank()) {
            Message.error("飞书机器人消息发送失败", result.getMessage());
        }
    }

    /**
     * 推送订单到企业微信群机器人
     */
    private void pushToWe(SubstanceOrder<?> order, String content) {
        // 构造企业微信机器人消息体，使用 text 类型消息格式
        Map<String, Object> payload = new HashMap<>();
        payload.put("msgtype", "text");
        Map<String, String> text = new HashMap<>();
        text.put("title", "您有新的订单，请及时处理");
        text.put("content", getContent(order, content, "we"));
        payload.put("text", text);

        RequestResult result = Request.of().post(OrderConfig.orderWeMessage, payload);

        if (result.isBlank()) {
            Message.error("企业微信机器人消息发送失败", result.getMessage());
        }
    }

    private String getContent(SubstanceOrder<?> order, String content, String type) {
        // 组装消息文本内容

        return "【新订单通知】" +
                n(type) +
                n(type) +
                "\uD83D\uDCB0 订单信息：" +
                n(type) +
                "·订单编号：" +
                order.getOrderNumber() +
                n(type) +
                "·金额：" +
                order.getFullPrice() +
                n(type) +
                n(type) +
                "\uD83D\uDC64 收件信息：" +
                n(type) +
                "·收件人：" +
                order.getAddress().getName() +
                " " +
                order.getAddress().getPhone() +
                n(type) +
                "·地址：" +
                order.getAddress().getFullAddress() +
                n(type) +
                n(type) +
                "\uD83D\uDCE6 商品明细：" +
                content.replaceAll("\n", n(type));
    }

    private static String n(String type) {
        return switch (type) {
            case "dd" -> "\n\n";
            case "email" -> "<br/>";
            default -> "\n";
        };
    }
}
