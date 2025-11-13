package com.jemmy.framework.component.ali.pay;

import com.alibaba.fastjson.JSONObject;
import com.alipay.api.AlipayApiException;
import com.alipay.api.AlipayClient;
import com.alipay.api.DefaultAlipayClient;
import com.alipay.api.domain.AlipayTradeCreateModel;
import com.alipay.api.domain.AlipayTradeRoyaltyRelationBindModel;
import com.alipay.api.domain.RoyaltyEntity;
import com.alipay.api.request.*;
import com.alipay.api.response.*;
import com.jemmy.config.AliPayConfig;
import com.jemmy.framework.component.json.JemmyArray;
import com.jemmy.framework.component.json.JemmyJson;
import com.jemmy.framework.component.order.Order;
import com.jemmy.framework.component.order.OrderRepository;
import com.jemmy.framework.component.order.refund.OrderRefund;
import com.jemmy.framework.component.order.sharing.OrderSharing;
import com.jemmy.framework.component.user.User;
import com.jemmy.framework.component.weixin.wxpay.entity.Sharing;
import com.jemmy.framework.config.Setting;
import com.jemmy.framework.controller.JpaController;
import com.jemmy.framework.utils.UuidUtils;
import com.jemmy.framework.utils.result.Result;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class AliPayController <E extends Order<U>, R extends OrderRepository<E, U>,  U extends User> {

    private final JpaController<E, R> controller;

    public AliPayController(JpaController<E, R> controller) {
        this.controller = controller;
    }


    public Result<String> createMPPay(E order) {
        //实例化客户端
        AlipayClient alipayClient = new DefaultAlipayClient(AliPayConfig.GATEWAY_URL, AliPayConfig.APPID, AliPayConfig.PRIVATE_KEY, "json", AliPayConfig.CHARSET, AliPayConfig.ALIPAY_PUBLIC_KEY, AliPayConfig.SIGN_TYPE);

        AlipayTradeCreateRequest request = new AlipayTradeCreateRequest();
        AlipayTradeCreateModel model = new AlipayTradeCreateModel();

        model.setOpAppId(order.getUser().getAuthorizationValue("ALIPAY_MP_OPENID"));
        model.setProductCode("QUICK_MSECURITY_PAY");
        request.setBizModel(model);
        request.setNotifyUrl(getCallbackUrl("AliPayMPCallback"));

        try {
            AlipayTradeCreateResponse response = alipayClient.sdkExecute(request);

            if (response.isSuccess()) {
                return Result.HTTP200(response.getBody());
            }

            return Result.HTTP400(response.getMsg());
        } catch (AlipayApiException e) {
            return Result.HTTP500(e.getMessage());
        }
    }

    /**
     * 退款
     */
    public Result<?> refund(OrderRefund refund) throws AlipayApiException {
        AlipayClient alipayClient = new DefaultAlipayClient(AliPayConfig.GATEWAY_URL, AliPayConfig.APPID, AliPayConfig.PRIVATE_KEY, "json", AliPayConfig.CHARSET, AliPayConfig.ALIPAY_PUBLIC_KEY, AliPayConfig.SIGN_TYPE);
        AlipayTradeRefundRequest request = new AlipayTradeRefundRequest();
        JSONObject bizContent = new JSONObject();
        bizContent.put("trade_no", refund.getPlatformOrderId());
        bizContent.put("refund_amount", String.format("%.2f", (double) refund.getAmount() / 100));
        bizContent.put("out_request_no", refund.getUuid());
        bizContent.put("refund_reason", refund.getRemark());

        request.setBizContent(bizContent.toString());
        AlipayTradeRefundResponse response = alipayClient.execute(request);

        if (!response.isSuccess()){
            return Result.HTTP500(response.getSubMsg());
        }

        return Result.HTTP200();
    }

    public Result<?> createH5Pay(E order, String return_url) throws AlipayApiException {
        AlipayClient alipayClient = new DefaultAlipayClient(AliPayConfig.GATEWAY_URL, AliPayConfig.APPID, AliPayConfig.PRIVATE_KEY, "json", AliPayConfig.CHARSET, AliPayConfig.ALIPAY_PUBLIC_KEY, AliPayConfig.SIGN_TYPE);

        AlipayTradeWapPayRequest request = new AlipayTradeWapPayRequest();
        //异步接收地址，仅支持http/https，公网可访问
        request.setNotifyUrl(getCallbackUrl("AliPayH5Callback"));
        //同步跳转地址，仅支持http/https
        request.setReturnUrl(return_url);

        JSONObject bizContent = new JSONObject();
        //商户订单号，商家自定义，保持唯一性
        bizContent.put("out_trade_no", order.getUuid());
        //支付金额，最小值0.01元
        bizContent.put("total_amount", String.format("%.2f", (double) order.getPrice() / 100));
        //订单标题，不可使用特殊符号
        bizContent.put("subject", escape(order.getName()));

        //手机网站支付默认传值QUICK_WAP_WAY
        bizContent.put("product_code", "QUICK_WAP_WAY");
        //bizContent.put("time_expire", "2022-08-01 22:00:00");

        //// 商品明细信息，按需传入
        //JSONArray goodsDetail = new JSONArray();
        //JSONObject goods1 = new JSONObject();
        //goods1.put("goods_id", "goodsNo1");
        //goods1.put("goods_name", "子商品1");
        //goods1.put("quantity", 1);
        //goods1.put("price", 0.01);
        //goodsDetail.add(goods1);
        //bizContent.put("goods_detail", goodsDetail);

        //// 扩展信息，按需传入
        JSONObject extendParams = new JSONObject();
        // 是否开启分账
        extendParams.put("royalty_freeze", order.isSharing() ? "true" : "false");
        bizContent.put("extend_params", extendParams);

        request.setBizContent(bizContent.toString());
        AlipayTradeWapPayResponse response = alipayClient.pageExecute(request,"POST");
        // 如果需要返回GET请求，请使用
//        AlipayTradeWapPayResponse response = alipayClient.pageExecute(request,"GET");
        String pageRedirectionData = response.getBody();

        if(!response.isSuccess()){
            return Result.HTTP500(response.getSubMsg());
        }

        return Result.HTTP200(pageRedirectionData);
    }

    public static Result<?> profitSharing(OrderSharing sharing, List<Sharing> sharingList) throws AlipayApiException {
        AlipayClient alipayClient = new DefaultAlipayClient(AliPayConfig.GATEWAY_URL, AliPayConfig.APPID, AliPayConfig.PRIVATE_KEY,"json",AliPayConfig.CHARSET, AliPayConfig.ALIPAY_PUBLIC_KEY, AliPayConfig.SIGN_TYPE);
        AlipayTradeOrderSettleRequest request = new AlipayTradeOrderSettleRequest();

        JemmyJson param = new JemmyJson();

        param.put("out_request_no", sharing.getUuid());
        param.put("trade_no", sharing.getPlatformOrderId());

        JemmyArray parameterList = new JemmyArray();

        for (Sharing item : sharingList) {
            JemmyJson parameter = new JemmyJson();
            parameter.put("trans_in", item.getAccount());
            parameter.put("trans_in_type", item.getType());
            parameter.put("amount", String.format("%.2f", (double) item.getAmount() / 100));
            parameter.put("desc", item.getDescription());
            parameterList.add(parameter);
        }

        param.put("royalty_parameters", parameterList);
        param.put("extend_params", new HashMap<>() {
            {
                put("royalty_finish", "true");
            }
        });

        request.setBizContent(JemmyJson.toJSONString(param));
        AlipayTradeOrderSettleResponse response = alipayClient.execute(request);

        if (!response.isSuccess()){
            return Result.HTTP500(response.getSubMsg());
        }

        return Result.HTTP200();
    }

    public static Result<?> profitSharingUser(String name, String account) throws AlipayApiException {
        AlipayClient alipayClient = new DefaultAlipayClient(AliPayConfig.GATEWAY_URL, AliPayConfig.APPID, AliPayConfig.PRIVATE_KEY,"json",AliPayConfig.CHARSET, AliPayConfig.ALIPAY_PUBLIC_KEY, AliPayConfig.SIGN_TYPE);

        AlipayTradeRoyaltyRelationBindRequest request = new AlipayTradeRoyaltyRelationBindRequest();
        AlipayTradeRoyaltyRelationBindModel model = new AlipayTradeRoyaltyRelationBindModel();
        model.setOutRequestNo(UuidUtils.getUUID32());

        List<RoyaltyEntity> receiverList = new ArrayList<>();
        RoyaltyEntity receiverList0 = new RoyaltyEntity();
        receiverList0.setType("loginName");
        receiverList0.setName(name);
        receiverList0.setAccount(account);
        receiverList0.setMemo("分销商");
        receiverList.add(receiverList0);
        model.setReceiverList(receiverList);
        request.setBizModel(model);
        AlipayTradeRoyaltyRelationBindResponse response = alipayClient.execute(request);

        if (!response.isSuccess()) {
            return Result.HTTP500(response.getSubMsg());
        }

        return Result.HTTP200();
    }

    private String getCallbackUrl(String name) {
        return String.format("%s/WebAPI/%s/%s", Setting.DOMAIN, controller.getEntity().getSimpleName(), name);
    }

    /**
     * 处理特殊字符
     */
    private String escape(String str) {
        return str.replace("%", "*");
    }
}
