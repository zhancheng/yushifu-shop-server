package com.jemmy.framework.component.weixin.wxpay.utils;

import com.github.wxpay.sdk.WXPayUtil;
import com.jemmy.config.WxConfig;
import com.jemmy.framework.component.json.JemmyJson;
import com.jemmy.framework.component.weixin.entity.SharingReceiver;
import com.jemmy.framework.component.weixin.wxpay.entity.Sharing;
import com.jemmy.framework.utils.StringUtils;
import com.jemmy.framework.utils.result.Result;
import com.jemmy.framework.utils.result.ResultCode;
import com.wechat.pay.java.core.Config;
import com.wechat.pay.java.core.RSAAutoCertificateConfig;
import com.wechat.pay.java.service.payments.nativepay.NativePayService;
import com.wechat.pay.java.service.payments.nativepay.model.Amount;
import com.wechat.pay.java.service.payments.nativepay.model.PrepayRequest;
import com.wechat.pay.java.service.payments.nativepay.model.PrepayResponse;
import org.apache.commons.lang.RandomStringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import javax.net.ssl.HttpsURLConnection;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
public class PayUtils {
    private static final Logger logger = LoggerFactory.getLogger(PayUtils.class);

    /**
     * 统一下单
     *
     * @return 统一下单 id
     * @throws Exception 异常处理
     */
    public static Result<Map<String, String>> createPrepayId(String appId, String mchId, String mchKey, String openid, Integer total_fee, String out_trade_no, String body, String ip, String notify_url, String trade_type, boolean sharing) throws Exception {
        // 统一下单地址
        String url = "https://api.mch.weixin.qq.com/pay/unifiedorder";

        Map<String, String> params = new HashMap<>();

        // 组合统一下单各种参数
        params.put("appid", appId); // 公众账号ID
        params.put("body", body); // 商品描述
        params.put("mch_id", mchId); // 商户号
        params.put("nonce_str", RandomStringUtils.randomAlphanumeric(32)); // 随机字符串
        params.put("notify_url", notify_url); // 通知地址

        if (StringUtils.isExist(openid)) {
            params.put("openid", openid); // 用户标识
        }

        params.put("out_trade_no", out_trade_no); // 商户订单号
        params.put("sign_type", "MD5"); // 签名类型
        params.put("spbill_create_ip", ip); // 终端IP
        params.put("total_fee", String.valueOf(total_fee)); // 标价金额
        params.put("trade_type", trade_type); // 交易类型
        params.put("profit_sharing", sharing ? "Y" : "N");

        // ASCII 排序
        StringBuilder sortedParams = SortUtils.mapByAscii(params);
        sortedParams.append("&key=").append(mchKey);
        String sign = WXPayUtil.MD5(sortedParams.toString());
        params.put("sign", sign);

        return post(url, WXPayUtil.mapToXml(params));
    }

    public static Result<Map<String, String>> createCorporatePayment(String appId, String mchId, String partner_trade_no, String openid, Integer amount, String desc, String ip) throws Exception {
        // 统一下单地址
        String url = "https://api.mch.weixin.qq.com/mmpaymkttransfers/promotion/transfers";

        Map<String, String> params = new HashMap<>();

        // 组合统一下单各种参数
        params.put("mch_appid", appId); // 商户号 ID
        params.put("mchid", mchId); // 商户号
        params.put("nonce_str", RandomStringUtils.randomAlphanumeric(32)); // 随机字符串
        params.put("check_name", "NO_CHECK"); // 校验用户姓名选项
        params.put("openid", openid); // 用户标识
        params.put("partner_trade_no", partner_trade_no); // 商户订单号
        params.put("sign_type", "MD5"); // 签名类型
        params.put("amount", String.valueOf(amount)); // 金额
        params.put("desc", desc); // 企业付款备注
        params.put("spbill_create_ip", ip);

        // ASCII 排序
        StringBuilder sortedParams = SortUtils.mapByAscii(params);
        sortedParams.append("&key=").append(WxConfig.mchKey);
        String sign = WXPayUtil.MD5(sortedParams.toString());
        params.put("sign", sign);

        Map<String, String> res = WXPayUtil.xmlToMap(WxPayUtil.doPostDataWithCert(url, WXPayUtil.mapToXml(params), mchId, WxConfig.certificate));

        if (res.get("return_code").equals("SUCCESS")) {
            return Result.<Map<String, String>>of(ResultCode.HTTP200).setData(res);
        }

        return Result.<Map<String, String>>of(ResultCode.HTTP400).putMessage(res.get("return_msg"));
    }

    public static Result<Map<String, Object>> createNativePayment(String notify_url) {
        // 使用自动更新平台证书的RSA配置
        // 建议将 config 作为单例或全局静态对象，避免重复的下载浪费系统资源
        Config config =
                new RSAAutoCertificateConfig.Builder()
                        .merchantId(WxConfig.mchId)
                        .privateKeyFromPath(WxConfig.certificate)
                        .merchantSerialNumber(WxConfig.certificateNo)
                        .apiV3Key(WxConfig.mchKeyV3)
                        .build();
        // 构建service
        NativePayService service = new NativePayService.Builder().config(config).build();
        // request.setXxx(val)设置所需参数，具体参数可见Request定义
        PrepayRequest request = new PrepayRequest();
        Amount amount = new Amount();
        amount.setTotal(100);
        request.setAmount(amount);
        request.setAppid(WxConfig.mpAppId);
        request.setMchid(WxConfig.mchId);
        request.setDescription("测试商品标题");
        request.setNotifyUrl(notify_url);
        request.setOutTradeNo("out_trade_no_001");
        // 调用下单方法，得到应答
        PrepayResponse response = service.prepay(request);
        // 使用微信扫描 code_url 对应的二维码，即可体验Native支付
        System.out.println(response.getCodeUrl());
        return Result.HTTP200(new JemmyJson(response));
    }

    /**
     * post 请求
     *
     * @param httpsUrl url
     * @param xmlStr   xml 参数
     * @return 请求结果
     */
    public static Result<Map<String, String>> post(String httpsUrl, String xmlStr) {
        try {
            HttpsURLConnection urlCon;
            urlCon = (HttpsURLConnection) (new URL(httpsUrl)).openConnection();
            urlCon.setDoInput(true);
            urlCon.setDoOutput(true);
            urlCon.setRequestMethod("POST");
            urlCon.setRequestProperty("Content-Length",
                    String.valueOf(xmlStr.getBytes().length));
            urlCon.setUseCaches(false);
            urlCon.getOutputStream().write(xmlStr.getBytes(StandardCharsets.UTF_8));
            urlCon.getOutputStream().flush();
            urlCon.getOutputStream().close();
            BufferedReader in = new BufferedReader(new InputStreamReader(
                    urlCon.getInputStream()));
            String line;
            StringBuilder stringBuilder = new StringBuilder();
            while ((line = in.readLine()) != null) {
                stringBuilder.append(line);
            }

            Map<String, String> res = WXPayUtil.xmlToMap(stringBuilder.toString());

            if (res.get("result_code").equals("SUCCESS")) {
                return Result.<Map<String, String>>of(ResultCode.HTTP200).setData(res);
            }

            return Result.<Map<String, String>>of(ResultCode.HTTP400).putMessage(res.get("err_code_des"));
        } catch (Exception e) {
            return Result.<Map<String, String>>of(ResultCode.HTTP500).putMessage(e.getMessage());
        }
    }

    /**
     * 分账
     */
    public static Result<?> profitSharing(String appId, String transactionId, String sharingId, List<Sharing> sharings) throws Exception {
        String url = "https://api.mch.weixin.qq.com/secapi/pay/profitsharing";

        Map<String, String> params = new HashMap<>();

        // 组合统一下单各种参数
        params.put("appid", appId); // 商户号 ID
        params.put("mch_id", WxConfig.mchId); // 商户号
        params.put("nonce_str", RandomStringUtils.randomAlphanumeric(32)); // 随机字符串
        params.put("transaction_id", transactionId); // 微信订单号
        params.put("sign_type", "HMAC-SHA256"); // 签名类型
        params.put("out_order_no", sharingId);
        params.put("receivers", JemmyJson.toJSONString(sharings));

        // ASCII 排序
        StringBuilder sortedParams = SortUtils.mapByAscii(params);
        sortedParams.append("&key=").append(WxConfig.mchKey);
        String sign = WXPayUtil.HMACSHA256(sortedParams.toString(), WxConfig.mchKey);
        params.put("sign", sign);

        Map<String, String> res = WXPayUtil.xmlToMap(WxPayUtil.doPostDataWithCert(url, WXPayUtil.mapToXml(params), WxConfig.mchId, WxConfig.certificate));

        if (res.get("return_code").equals("SUCCESS")) {
            return Result.<Map<String, String>>of(ResultCode.HTTP200).setData(res);
        }

        return Result.<Map<String, String>>of(ResultCode.HTTP400).putMessage(res.get("return_msg"));
    }

    /**
     * 添加分账用户
     */
    public static Result<?> profitSharingUser(String appId, SharingReceiver receiver) throws Exception {
        String url = "https://api.mch.weixin.qq.com/pay/profitsharingaddreceiver";

        Map<String, String> params = new HashMap<>();

        // 组合统一下单各种参数
        params.put("appid", appId); // 商户号 ID
        params.put("mch_id", WxConfig.mchId); // 商户号
        params.put("nonce_str", RandomStringUtils.randomAlphanumeric(32)); // 随机字符串
        params.put("sign_type", "HMAC-SHA256"); // 签名类型
        params.put("receiver", JemmyJson.toJSONString(receiver));

        // ASCII 排序
        StringBuilder sortedParams = SortUtils.mapByAscii(params);
        sortedParams.append("&key=").append(WxConfig.mchKey);
        String sign = WXPayUtil.HMACSHA256(sortedParams.toString(), WxConfig.mchKey);
        params.put("sign", sign);

        return post(url, WXPayUtil.mapToXml(params));
    }

    /**
     * 退款
     */
    public static Result<?> refund(String appId, String outTradeNo, String outRefundNo, Integer amount, String notify_url) throws Exception {
        String url = "https://api.mch.weixin.qq.com/secapi/pay/refund";

        Map<String, String> params = new HashMap<>();

        // 组合统一下单各种参数
        params.put("appid", appId); // 商户号 ID
        params.put("mch_id", WxConfig.mchId); // 商户号
        params.put("nonce_str", RandomStringUtils.randomAlphanumeric(32)); // 随机字符串
        params.put("sign_type", "HMAC-SHA256"); // 签名类型
        params.put("out_trade_no", outTradeNo); // 商户订单号
        params.put("out_refund_no", outRefundNo); // 商户退款单号
        params.put("total_fee", String.valueOf(amount)); // 订单金额
        params.put("refund_fee", String.valueOf(amount)); // 退款金额
        params.put("notify_url", notify_url); // 退款结果通知

        // ASCII 排序
        StringBuilder sortedParams = SortUtils.mapByAscii(params);
        sortedParams.append("&key=").append(WxConfig.mchKey);
        String sign = WXPayUtil.HMACSHA256(sortedParams.toString(), WxConfig.mchKey);
        params.put("sign", sign);

        Map<String, String> res = WXPayUtil.xmlToMap(WxPayUtil.doPostDataWithCert(url, WXPayUtil.mapToXml(params), WxConfig.mchId, WxConfig.certificate));

        System.out.println(JemmyJson.toJSONString(res));

        if (res.get("return_code").equals("SUCCESS")) {
            return Result.<Map<String, String>>of(ResultCode.HTTP200).setData(res);
        }

        return Result.<Map<String, String>>of(ResultCode.HTTP400).putMessage(res.get("return_msg"));
    }
}
