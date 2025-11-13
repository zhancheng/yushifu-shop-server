package com.jemmy.framework.component.order.substance;

import com.jemmy.config.RequestPath;
import com.jemmy.config.WxConfig;
import com.jemmy.framework.auto.api.annotation.Get;
import com.jemmy.framework.auto.api.annotation.Post;
import com.jemmy.framework.auto.param.AutoParam;
import com.jemmy.framework.auto.param.AutoParamType;
import com.jemmy.framework.component.json.JemmyArray;
import com.jemmy.framework.component.json.JemmyJson;
import com.jemmy.framework.component.order.OrderConfig;
import com.jemmy.framework.component.order.OrderController;
import com.jemmy.framework.component.order.OrderExtraPrice;
import com.jemmy.framework.component.order.PaymentPlatform;
import com.jemmy.framework.component.order.substance.address.PackageAddressController;
import com.jemmy.framework.component.order.substance.delivery.DeliveryCompany;
import com.jemmy.framework.component.order.substance.info.OrderInfoController;
import com.jemmy.framework.component.user.User;
import com.jemmy.framework.component.user.UserUtils;
import com.jemmy.framework.component.user.notification.Notification;
import com.jemmy.framework.component.user.notification.NotificationType;
import com.jemmy.framework.component.user.point.UserPointController;
import com.jemmy.framework.component.weixin.WxController;
import com.jemmy.framework.component.weixin.WxNotify;
import com.jemmy.framework.component.weixin.access_token.AccessTokenInt;
import com.jemmy.framework.component.weixin.entity.WeMessageParam;
import com.jemmy.framework.exception.ResultException;
import com.jemmy.framework.utils.*;
import com.jemmy.framework.utils.request.ParamParse;
import com.jemmy.framework.utils.request.Request;
import com.jemmy.framework.utils.request.RequestResult;
import com.jemmy.framework.utils.result.Result;
import com.jemmy.shop.config.FunctionModule;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.lang.NonNull;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.support.TransactionCallbackWithoutResult;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;

public class SubstanceOrderController<E extends SubstanceOrder<U>, R extends SubstanceOrderRepository<E, U>, U extends User> extends OrderController<E, R, U> implements SubstanceOrderControllerImp<E> {

    private final PackageAddressController packageAddressController = SpringBeanUtils.getBean(PackageAddressController.class);

    public SubstanceOrderController(String prefix) {
        super(prefix);
        // 添加订单信息管理器
        OrderInfoController.add(this);

        WxNotify.on("trade_manage_order_settlement", (data) -> {
            if (data.containsKey("confirm_receive_time")) {
                confirmReceipt(data.getString("merchant_trade_no"));
            }
        });
    }

    @Override
    public void before(ParamParse param, E order) {
        order.setRemark(param.getString("remark", true));
        super.before(param, order);
    }

    @Override
    public void after(E order) {
        order.changeTransportStatus("WAITING_ACCEPT");

        // 自动接单
        if (OrderConfig.autoAccept) {
            // 当订单配送途径为自提时，修改状态为待取货，否则为待配送
            order.changeTransportStatus(order.getPathway().equals(3) ? "WAITING_GET" : "WAITING_DELIVERED");
        }

        super.after(order);
    }

    /**
     * 发货
     */
    @Post(title = "发货", path = RequestPath.ADMIN)
    public Result<?> delivery(@AutoParam String uuid, @AutoParam String expressNumber, @AutoParam(type = AutoParamType.ID_TO_ENTITY) DeliveryCompany expressCompany) {
        E order = controller.findByUuid(uuid).get();

        if (order.getPaymentStatus() != 1 || !order.getTransportStatus().equals("WAITING_SHIPMENTS")) {
            return Result.HTTP400("当前订单状态不可操作");
        }

        controller.transaction.execute(new TransactionCallbackWithoutResult() {
           @Override
           protected void doInTransactionWithoutResult(@NonNull TransactionStatus status) {
               order.setExpressNumber(expressNumber);
               order.setExpressCompany(expressCompany);
               order.changeTransportStatus("WAITING_RECEIPT");

               // 微信小程序订单
               if (order.getPaymentPlatform().equals(PaymentPlatform.WE_WXPAY)) {
                   WeMessageParam weMessageParam = new WeMessageParam();

                   weMessageParam.setTemplate_id(WxConfig.weDeliverTemplateId);
                   weMessageParam.setTouser(order.getUser().getAuthorizationValue("we_openid"));

                   weMessageParam.setData(new HashMap<>() {
                       {
                           // 商品信息
                           put("thing1", new HashMap<String, String>() { { put("value", order.getName()); } });
                           // 订单编号
                           put("character_string6", new HashMap<String, String>() { { put("value", order.getOrderNumber()); } });
                           // 快递公司
                           put("thing7", new HashMap<String, String>() { { put("value", expressCompany.getDeliveryName()); } });
                           // 快递单号
                           put("character_string8", new HashMap<String, String>() { { put("value", expressNumber); } });
                           // 发货时间
                           put("date4", new HashMap<String, String>() { { put("value", DateUtils.formatNow()); } });
                       }
                   });

                   // 发送微信订阅消息
                   WxController.sendWeMessage(weMessageParam);
               }

               // 发送通知
               sendNotification(order, expressNumber,  expressCompany);
               // 微信小程序订单发货信息上报
               weAppOrderDelivery(order, expressNumber,  expressCompany, 1);

               controller.save(order).throwout();
           }
       });

        return Result.HTTP200();
    }

    public Result<?> virtualDelivery(@AutoParam String uuid) {
        E order = controller.findByUuid(uuid).get();

        if (order.getPaymentStatus() != 1 || !order.getTransportStatus().equals("WAITING_SHIPMENTS")) {
            return Result.HTTP400("当前订单状态不可操作");
        }

        order.changeTransportStatus("WAITING_RECEIPT");

        // 发送通知
        sendNotification(order, null,  null);
        // 微信小程序订单发货信息上报
        weAppOrderDelivery(order, null,  null, 3);

        controller.save(order).throwout();

        return Result.HTTP200();
    }

    /**
     * 取消订单
     * @param uuid 订单 UUID
     */
    @Post
    @Override
    public Result<?> cancel(@AutoParam String uuid) {
        E e = repository.findByUuidAndUser(uuid, UserUtils.getUser(uClass));

        if (e == null) {
            return Result.HTTP404();
        }

        if (ClassUtils.isExist(e.getTransportStatus()) && !ClassUtils.equals(e.getTransportStatus(), "WAITING_ACCEPT")) {
            return Result.HTTP400("商家已接单，暂不支持取消订单，请联系客服！");
        }

        // 未支付，可以取消
        if (e.getPaymentStatus().equals(0)) {
            e.setPaymentStatus(2); // 取消状态值为 2
            // 触发关闭订单前事件
            cancelBefore(e);
            // 保存更新
            controller.onlySave(e);
            // 返回 200
            return Result.HTTP200();
        }

        return Result.HTTP200();
    }

    @Post(title = "确认收货")
    public Result<?> confirmReceipt(@AutoParam String uuid) {
        E e = repository.findByUuidAndUser(uuid, UserUtils.getUser(uClass));

        if (e == null) {
            return Result.HTTP404();
        }

        // 校验状态，仅待收货状态可以确认收货
        if (!e.getTransportStatus().equals("WAITING_RECEIPT")) {
            return Result.HTTP400("当前订单状态不支持确认收货！");
        }

        e.changeTransportStatus("WAITING_COMMENT");
        // 保存
        controller.onlySave(e);

        return Result.HTTP200();
    }

    @Post
    @Override
    public Result<E> create(@AutoParam(type = AutoParamType.JSON) JemmyJson param) throws Exception {
        E e = getEntity().getConstructor().newInstance();

        ParamParse p = new ParamParse(param);

        // 写入用户信息
        e.setUser(UserUtils.getUser(uClass));
        // 配送渠道
        Integer pathway = param.getInteger("pathway");
        // 送货上门或快递配送均需要地址
        if (ClassUtils.isExist(pathway) && (pathway.equals(1) || pathway.equals(2))) {
            e.setAddress(packageAddressController.findByUuid(p.getString("address")).get());
        }
        // 配送方式
        e.setPathway(pathway);

        this.before(p, e);

        if (ClassUtils.isExist(e.getExtraPrices())) {
            Integer totalPrice = e.getTotalPrice();

            for (OrderExtraPrice extraPrice : e.getExtraPrices()) {
                if (extraPrice.getPrice() != null) {
                    totalPrice += extraPrice.getPrice();
                }
            }

            // 支付价格不能小于0
            if (totalPrice < 0) {
                totalPrice = 0;
            }

            // 写入支付价格
            e.setPrice(totalPrice);
        } else {
            // 写入支付价格，总价减去优惠价
            e.setPrice(e.getTotalPrice());
        }

        return this.saveOrder(e);
    }

    @Override
    public Page<E> status(String type, User user, PageRequest page) {
        switch (type) {
            case "processing" -> {
                List<String> transportStatus = new ArrayList<>();
                transportStatus.add("WAITING_ACCEPT"); // 待接单
                transportStatus.add("WAITING_DELIVERED"); // 待配送
                transportStatus.add("WAITING_GET"); // 待取货
                transportStatus.add("WAITING_SHIPMENTS"); // 待发货
                return repository.findAllByUserAndStatusNotAndPaymentStatusAndTransportStatusIsIn(user, 2, 1, transportStatus, page);
            }
            case "success" -> repository.findAllByUserAndStatusNotAndPaymentStatusAndTransportStatusIsIn(user, 2, 1, ListUtils.of("SUCCESS"), page);
        }
        return null;
    }

    @Post(title = "更新地址")
    public Result<?> updateAddress(@AutoParam String uuid, @AutoParam String address) {
        E e = repository.findByUuidAndUser(uuid, UserUtils.getUser(uClass));

        if (e == null) {
            return Result.HTTP404();
        }

        // 校验状态，仅待接单状态可以修改地址
        if (ClassUtils.isExist(e.getTransportStatus()) && !e.getTransportStatus().equals("WAITING_ACCEPT") && ClassUtils.isExist(e.getAddress())) {
            return Result.HTTP400("当前订单状态不支持修改地址！");
        }

        // 写入地址
        e.setAddress(packageAddressController.controller.findByUuid(address).get());

        return controller.save(e);
    }

    @Get(title = "创建运费支付")
    public Result<?> createFreight(@AutoParam String uuid) {
        E e = repository.findByUuidAndUser(uuid, UserUtils.getUser(uClass));

        if (e == null) {
            return Result.HTTP404();
        }

        // 校验状态，仅待支付状态可以修改地址
        if (ClassUtils.isExist(e.getTransportStatus()) && !e.getTransportStatus().equals("WAITING_PAY")) {
            return Result.HTTP400("当前订单状态不支持修改地址！");
        }

        return Result.HTTP200();
    }

    /**
     * 发送发货通知
     */
    private void sendNotification(E order, String expressNumber, DeliveryCompany expressCompany) {
        JemmyJson param = new JemmyJson();

        param.put("order_uuid", order.getUuid());
        param.put("title", order.getName());

        if (expressNumber != null) {
            param.put("express_number", expressNumber);
        }

        if (expressCompany != null) {
            param.put("express_company", expressCompany.getDeliveryName());
        }

        // 发送通知
        Notification.send(NotificationType.SUBSTANCE_ORDER_DELIVERY, order.getUser().getUuid(), String.format("您的订单：%s，发货啦，请注意查收！", order.getOrderNumber()), param);
    }

    /**
     * 微信小程序订单发货信息上报
     */
    private void weAppOrderDelivery(E order, String expressNumber, DeliveryCompany expressCompany, Integer logisticsType) {
        if (OrderConfig.weAppOrder && order.getPaymentPlatform().equals(PaymentPlatform.WE_WXPAY)) {
            JemmyJson shippingParam = new JemmyJson();

            JemmyJson orderKey = new JemmyJson();

            orderKey.put("order_number_type", "");
            orderKey.put("transaction_id", order.getPlatformNumber());
            orderKey.put("mchid", WxConfig.mchId);
            orderKey.put("out_trade_no", order.getOrderNumber());

            shippingParam.put("order_key", orderKey);
            shippingParam.put("logistics_type", logisticsType);
            shippingParam.put("delivery_mode", "UNIFIED_DELIVERY");

            JemmyArray shippingList = new JemmyArray();

            JemmyJson shippingListItem = new JemmyJson();

            shippingListItem.put("item_desc", "商品");
            shippingListItem.put("tracking_no", expressNumber);
            shippingListItem.put("express_company", expressCompany.getDeliveryId());

            JemmyJson contact = new JemmyJson();

            contact.put("receiver_contact", FormUtils.maskPhone(order.getAddress().getPhone()));

            shippingListItem.put("contact", contact);

            shippingList.add(shippingListItem);

            shippingParam.put("shipping_list", shippingList);
            shippingParam.put("upload_time", DateUtils.formatNow());

            RequestResult result = Request.of().post("https://api.weixin.qq.com/wxa/sec/order/upload_shipping_info?access_token=" + AccessTokenInt.WE.get(), shippingParam);

            System.out.println(result.toJson());
        }
    }

    /**
     * 定时关闭已超时订单
     */
    @Scheduled(fixedDelay = 60 * 1000)
    public void timerProcessOrder() {
        List<E> cancelList = controller.criteria.list((spec, cb) -> {
            // 支付状态为 0 且创建时间小于当前时间减去 15 分钟
            spec.addPredicate(root -> cb.and(cb.equal(root.get("paymentStatus"), 0), cb.lessThan(root.get("createdDate"), new Date(System.currentTimeMillis() - 15 * 60 * 1000))));
        });

        if (!cancelList.isEmpty()) {
            for (E order : cancelList) {
                order.setPaymentStatus(2);
                // 触发关闭订单前事件
                cancelBefore(order);
            }

            controller.saveAll(cancelList);
        }

        List<E> confirmList = controller.criteria.list((spec, cb) -> {
            // 配送状态为 WAITING_RECEIPT 且 发货时间 (deliveryDate) 小于当前时间10天
            spec.addPredicate(root -> cb.and(cb.equal(root.get("transportStatus"), "WAITING_RECEIPT"), cb.lessThan(root.get("deliveryDate"), Date.from(LocalDateTime.now().minusDays(10).atZone(ZoneId.systemDefault()).toInstant()))));
        });

        if (!confirmList.isEmpty()) {
            for (E order : confirmList) {
                order.changeTransportStatus("WAITING_COMMENT");
                order.setTransactionDate(new Date());
            }

            controller.saveAll(confirmList);
        }

        List<E> successList = controller.criteria.list((spec, cb) -> {
            // 配送状态为 WAITING_COMMENT 且 成交时间 (transactionDate) 小于当前时间10天
            spec.addPredicate(root -> cb.and(cb.equal(root.get("transportStatus"), "WAITING_COMMENT"), cb.lessThan(root.get("transactionDate"), Date.from(LocalDateTime.now().minusDays(10).atZone(ZoneId.systemDefault()).toInstant()))));
        });

        if (!successList.isEmpty()) {
            for (E order : successList) {
                setSuccess(order);
            }

            controller.saveAll(successList);
        }
    }

    public Page<E> findAllByTypeToPage(String type, Pageable pageable) {

        switch (type) {
            case "TODOS":
                return repository.findAllByStatusNotAndPaymentStatusAndTransportStatus(2, 1, "WAITING_ACCEPT", pageable);
            case "ALL":
                return repository.findAllByStatusNotAndPaymentStatus(2, 1, pageable);
        }

        throw new ResultException("The type value is not defined");
    }

    private void setSuccess(E order) {
        order.changeTransportStatus("SUCCESS");

        if (order.getPaymentType() == 0) {
            // 赠送积分
            long point = (long) (order.getPrice() / 100.0);

            if (point > 0) {
                UserPointController.record(uClass.getSimpleName(), order.getUser().getUuid(), point, "支付返积分");
            }
        }
    }
}
