package com.jemmy.framework.component.order;

import com.alipay.api.AlipayApiException;
import com.alipay.api.internal.util.AlipaySignature;
import com.github.wxpay.sdk.WXPayUtil;
import com.jemmy.config.AliPayConfig;
import com.jemmy.config.RequestPath;
import com.jemmy.config.WxConfig;
import com.jemmy.framework.annotation.EntityAttr;
import com.jemmy.framework.auto.api.annotation.Get;
import com.jemmy.framework.auto.api.annotation.Post;
import com.jemmy.framework.auto.param.AutoParam;
import com.jemmy.framework.auto.param.AutoParamType;
import com.jemmy.framework.component.ali.pay.AliPayController;
import com.jemmy.framework.component.json.JemmyJson;
import com.jemmy.framework.component.order.expense.ExpenseRecordController;
import com.jemmy.framework.component.order.refund.OrderRefund;
import com.jemmy.framework.component.order.refund.OrderRefundController;
import com.jemmy.framework.component.order.refund.RefundStatus;
import com.jemmy.framework.component.order.sharing.OrderSharing;
import com.jemmy.framework.component.order.sharing.OrderSharingController;
import com.jemmy.framework.component.order.sharing.SharingStatus;
import com.jemmy.framework.component.order.substance.message.OrderMessage;
import com.jemmy.framework.component.user.User;
import com.jemmy.framework.component.user.UserUtils;
import com.jemmy.framework.component.user.point.UserPointController;
import com.jemmy.framework.component.weixin.wxpay.WxPayController;
import com.jemmy.framework.component.weixin.wxpay.entity.Sharing;
import com.jemmy.framework.component.weixin.wxpay.utils.PayUtils;
import com.jemmy.framework.config.Setting;
import com.jemmy.framework.controller.JpaController;
import com.jemmy.framework.data.sql.Sql;
import com.jemmy.framework.exception.OrderException;
import com.jemmy.framework.exception.ResultException;
import com.jemmy.framework.utils.*;
import com.jemmy.framework.utils.request.IpUtil;
import com.jemmy.framework.utils.request.ParamParse;
import com.jemmy.framework.utils.result.Result;
import com.jemmy.framework.utils.result.ResultCode;
import jakarta.servlet.http.HttpServletRequest;
import org.apache.commons.codec.digest.DigestUtils;
import org.apache.commons.lang.UnhandledException;
import org.bouncycastle.jce.provider.BouncyCastleProvider;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.lang.NonNull;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.support.TransactionCallbackWithoutResult;
import org.springframework.transaction.support.TransactionTemplate;

import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import java.io.UnsupportedEncodingException;
import java.math.BigDecimal;
import java.security.Security;
import java.text.SimpleDateFormat;
import java.util.*;

public class OrderController<E extends Order<U>, R extends OrderRepository<E, U>, U extends User> extends JpaController<E, R> implements OrderControllerImp<E> {

    private final TransactionTemplate transactionTemplate = new TransactionTemplate(SpringBeanUtils.getBean(PlatformTransactionManager.class));

    protected final Class<U> uClass;

    private final LockMap<String> keyLock = LockMap.forLargeKeySet();

    private final Sql<E> sql = new Sql<>(this.getEntity());

    private final String table;

    protected final WxPayController<E, R, U> wxPayController;

    public AliPayController<E, R, U> aliPayController;

    private final static SimpleDateFormat formatter = new SimpleDateFormat("yyyyMMddHHmmss");

    /** 订单号前缀 */
    private final String prefix;

    private final ExpenseRecordController expenseRecordController = SpringBeanUtils.getBean(ExpenseRecordController.class);

    private final OrderSharingController orderSharingController = SpringBeanUtils.getBean(OrderSharingController.class);

    private final OrderRefundController orderRefundController = SpringBeanUtils.getBean(OrderRefundController.class);

    public OrderController(String prefix) {
        this.uClass = ClassUtils.getGeneric(getClass(), 2);
        this.prefix = prefix;

        this.wxPayController = new WxPayController<>(this);
        this.aliPayController = new AliPayController<>(this);

        this.table = EntityUtils.getTableName(this.getEntity());

        EntityAttr entityAttr = this.getEntity().getAnnotation(EntityAttr.class);

        String name = "";

        if (entityAttr != null) {
            name = entityAttr.value();
        }

        if (StringUtils.isBlank(name)) {
            name = this.getEntity().getSimpleName();
        }

        OrderStatisticsController.add(name, this);
    }

//    @Post
    public Result<?> testPay(@AutoParam E order) {
        // 已支付状态
        order.setPaymentStatus(1);
        // 支付时间
        order.setPaymentDate(new Date());
        // 写入支付平台
        order.setPaymentPlatform(PaymentPlatform.WXPAY);

        // 触发后置事件
        this.after(order);

        // 处理支付成功事件
        this.paymentSuccess(order);

        // 保存
        controller.save(order);

        return Result.HTTP200();
    }

    /**
     * 创建实体
     */
    @Post
    public Result<E> create(@AutoParam(type = AutoParamType.JSON) JemmyJson param) throws Exception {
        try {
            keyLock.lock(getEntity().getSimpleName() + "_create");
            // 实例化
            E e = getEntity().getConstructor().newInstance();
            // 写入用户信息
            e.setUser(UserUtils.getUser(uClass));
            // 触发前置事件
            this.before(new ParamParse(param), e);
            // 创建订单
            return this.create(e);
        } catch (InterruptedException e) {
            throw new RuntimeException("Thread lock exception");
        } finally {
            keyLock.unlock(getEntity().getSimpleName() + "_create");
        }
    }

    /**
     * 创建订单
     */
    public Result<E> create(E order) {
        if (ClassUtils.isExist(order.getExtraPrices())) {
            Integer totalPrice = order.getTotalPrice();

            for (OrderExtraPrice extraPrice : order.getExtraPrices()) {
                if (extraPrice.getPrice() != null) {
                    totalPrice += extraPrice.getPrice();
                }
            }

            // 支付价格不能小于0
            if (totalPrice < 0) {
                totalPrice = 0;
            }

            // 写入支付价格
            order.setPrice(totalPrice);
        } else {
            // 写入支付价格，总价减去优惠价
            order.setPrice(order.getTotalPrice());
        }

        return this.saveOrder(order);
    }

    @Post(title = "积分支付")
    public Result<?> pointPay(@AutoParam String uuid) {
        U user = UserUtils.getUser(uClass);
        E order = repository.findByUuidAndUser(uuid, user);

        if (order == null) {
            return Result.HTTP404();
        }

        if (order.getPaymentStatus() != 0) {
            return switch (order.getPaymentStatus()) {
                case 1 -> Result.HTTP400("订单已支付");
                case 2 -> Result.HTTP400("订单已取消");
                case 3 -> Result.HTTP400("订单已退款");
                default -> Result.HTTP400("当前订单状态不支持积分支付");
            };
        }

        if (order.getPoint() == null || order.getPoint() == 0) {
            return Result.HTTP400("订单未使用积分");
        }

        if (order.getPoint() > user.getPoints()) {
            return Result.HTTP400("积分不足");
        }

        order.addExtraPrice(new OrderExtraPrice("积分支付", -order.getTotalPrice()));
        order.setPrice(0);
        // 已支付状态
        order.setPaymentStatus(1);
        // 支付时间
        order.setPaymentDate(new Date());
        // 写入支付平台
        order.setPaymentPlatform(PaymentPlatform.POINT);

        // 触发后置事件
        this.after(order);
        // 处理支付成功事件
        this.paymentSuccess(order);
        // 保存
        controller.save(order).throwout();

        // 扣除积分
        UserPointController.record(uClass.getSimpleName(), user.getUuid(), -order.getPoint(), "订单支付");
        user.setPoints(user.getPoints() - order.getPoint());
        user.save();

        return Result.HTTP200();
    }

    @Post(title = "申请退款")
    public Result<?> applyRefund(@AutoParam String uuid, @AutoParam String remark) {
        E order = repository.findByUuidAndUser(uuid, UserUtils.getUser(uClass));

        if (order == null) {
            return Result.HTTP404();
        }

        if (order.getPaymentStatus() != 1) {
            return switch (order.getPaymentStatus()) {
                case 0 -> Result.HTTP400("订单未支付");
                case 2 -> Result.HTTP400("订单已取消");
                case 3 -> Result.HTTP400("订单已退款");
                default -> Result.HTTP400("当前订单状态不支持退款");
            };
        }

        OrderRefund refund = new OrderRefund();

        refund.setEntity(this.getEntity().getSimpleName());
        refund.setOrderId(order.getUuid());
        refund.setRemark(remark);
        refund.setAmount(order.getPrice());
        refund.setPaymentPlatform(order.getPaymentPlatform());
        refund.setPlatformOrderId(order.getPlatformNumber());

        Result<String> result = orderRefundController.apply(refund);

        if (result.isBlank()) {
            return result;
        }

        // 退款审核中状态
        order.setPaymentStatus(6);
        order.addMessage(new OrderMessage("订单退款申请已提交，请等待审核！退款原因：" + remark).save());
        order.save();

        return Result.HTTP200();
    }

    @Post(title = "取消退款申请")
    public Result<?> cancelRefund(@AutoParam String uuid) {
        E order = repository.findByUuidAndUser(uuid, UserUtils.getUser(uClass));

        switch (order.getPaymentStatus()) {
            case 4:
                return Result.HTTP400("订单已退款，不可取消");
            case 5:
                return Result.HTTP400("订单退款中，不可取消");
            default:
                if (order.getPaymentStatus() != 6) {
                    return Result.HTTP400("当前订单状态不支持取消退款申请");
                }
        }

        order.addMessage(new OrderMessage("订单退款申请已取消，原因：用户自行取消").save());
        // 恢复正常状态
        order.setPaymentStatus(1);
        // 保存
        order.save();

        return Result.HTTP200();
    }

    /**
     * 退款
     */
    @Post(path = RequestPath.ADMIN)
    public Result<?> refund(@AutoParam String uuid) {
        E order = repository.findByUuid(uuid);

        if (order == null) {
            return Result.HTTP404();
        }

        PaymentPlatform platform = order.getPaymentPlatform();

        OrderRefund refund = new OrderRefund(this.getEntity().getSimpleName(), order.getUuid(), order.getPrice(), PaymentPlatform.WXPAY, order.getPlatformNumber(), "管理员发起退款", RefundStatus.REFUNDING);

        transactionTemplate.execute(new TransactionCallbackWithoutResult() {
            @Override
            protected void doInTransactionWithoutResult(@NonNull TransactionStatus status) {
                try {
                    switch (platform) {
                        case WXPAY -> {
                            refund.setPaymentPlatform(PaymentPlatform.WXPAY);
                            refund.save();
                            // 发起微信退款
                            PayUtils.refund(WxConfig.mpAppId, order.getUuid(), refund.getUuid(), order.getPrice(), getCallbackUrl("WxRefundCallback")).throwout();
                            // 订单退款中状态
                            order.setPaymentStatus(5);
                        }
                        case ALIPAY -> {
                            refund.setPaymentPlatform(PaymentPlatform.ALIPAY);
                            // 保存
                            refund.save();
                            // 发起支付宝退款
                            aliPayController.refund(refund).throwout();
                            // 订单退款成功状态
                            order.setPaymentStatus(4);
                            // 退款成功
                            refund.setRefundStatus(RefundStatus.SUCCESS);
                            // 保存
                            refund.save();
                        }
                        default -> throw new RuntimeException("不支持的支付平台");
                    }
                } catch (ResultException e) {
                    throw e;
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }

                // 保存
                controller.onlySave(order);
            }
        });

        return Result.HTTP200();
    }

    @Get
    public Result<E> findByUuid(@AutoParam String uuid) {
        return controller.examineFind(repository.findByUuidAndUser(uuid, UserUtils.getUser(uClass)));
    }

    @Post(title = "创建H5支付")
    public Result<Map<String, String>> createH5Pay(@AutoParam E order) {
        return wxPayController.createH5Pay(order);
    }

    @Post
    public Result<Map<String, String>> createJSPay(@AutoParam E order) {
        return wxPayController.createJSPay(order);
    }

    @Post
    public Result<Map<String, String>> createWeiXinPay(@AutoParam E order) {
        return wxPayController.createPay(order);
    }

    @Get
    public Result<Map<String, String>> createNativePay(@AutoParam E order) {
        return wxPayController.createNativePay(order);
    }

    @Get
    public Result<Integer> getPaymentStatus(@AutoParam String uuid) {
        Result<E> result = controller.findByUuid(uuid);
        return Result.HTTP200(result.get().getPaymentStatus());
    }

    /**
     * 取消订单
     * @return 状态值
     */
    @Post
    public Result<?> cancel(@AutoParam String order) {
        E e = repository.findByUuidAndUser(order, UserUtils.getUser(uClass));

        if (e == null) {
            return Result.HTTP403();
        }

        if (e.getPaymentStatus() != 0) {
            switch (e.getPaymentStatus()) {
                case 1:
                    // 订单已付款
                    return Result.of(ResultCode.HTTP203).setMessage("The order has been paid, and refunds are not currently supported. If you need help, please contact customer service!").setCode("PAID");
                case 2:
                    // 订单已取消
                    return Result.of(ResultCode.HTTP203).setMessage("The order has been cancelled, please contact customer service if you need help!").setCode("CANCELLED");
            }
        }
        // 写入取消状态
        e.setPaymentStatus(2);
        // 触发取消事件
        this.cancelBefore(e);
        // 保存
        controller.onlySave(e);

        return Result.HTTP200();
    }

    /**
     * 删除（隐藏）订单
     * @return 状态值
     */
    @Post
    public Result<?> delete(@AutoParam E order, @AutoParam User user) {
        if (!order.getUser().equals(user)) {
            return Result.HTTP403();
        }

        order.setStatus(2);

        return controller.save(order).setData(null);
    }

    /**
     * 获取所有用户订单
     * @param page 页码
     * @return 页面实体
     */
    @Get
    public Result<Page<E>> findAllByUserToPage(@AutoParam String type, @AutoParam Integer page, @AutoParam(required = false, defaults = "10") Integer pageSize) {
        U user = UserUtils.getUser(uClass);
        PageRequest p = PageRequest.of(page, pageSize, Sort.Direction.DESC, "createdDate");

        Page<E> result = this.status(type, user, p);

        if (result != null) {
            return Result.HTTP200(result);
        }

        return switch (type) {
            case "all" -> Result.<Page<E>>HTTP200().setData(repository.findAllByUserAndStatusNot(user, p, 2));
            case "unpaid" -> Result.HTTP200(repository.findAllByUserAndStatusNotAndPaymentStatus(user, p, 2, 0));
            case "success" -> Result.HTTP200(repository.findAllByUserAndStatusNotAndPaymentStatus(user, p, 2, 1));
            default -> Result.HTTP400("The type value is not defined");
        };
    }

    /**
     * 支付免费订单
     */
    @Post
    public Result<?> payFreeOrder(@AutoParam String order) {
        E e = repository.findByUuidAndUser(order, UserUtils.getUser(uClass));

        if (e == null) {
            return Result.HTTP403();
        }

        if (e.getPrice() > 0) {
            return Result.of(ResultCode.HTTP203).setMessage("The payment amount required for the current order is greater than 0");
        }

        // 已支付状态
        e.setPaymentStatus(1);
        // 支付时间
        e.setPaymentDate(new Date());
        // 触发后置事件
        this.after(e);
        // 处理支付成功事件
        this.paymentSuccess(e);
        // 保存
        controller.save(e);

        return Result.HTTP200();
    }

    /**
     * 微信退款回调
     * @return 状态码
     */
    @Post
    public String wxRefundCallback(HttpServletRequest request) throws Exception {
        com.jemmy.framework.utils.request.RequestParam requestParam = new com.jemmy.framework.utils.request.RequestParam(request);

        Map<String, String> param = WXPayUtil.xmlToMap(requestParam.getXmlParams());

        if (!param.get("return_code").equals("SUCCESS")) {
            throw OrderException.wxPay(param.get("return_msg"));
        }

        System.out.println(param);

        // 解密 req_info
        String req_info = param.get("req_info");

        String decryptData = aesDecrypt(req_info, WxConfig.mchKey);

        Map<String, String> refundParam = WXPayUtil.xmlToMap(decryptData);

        OrderRefund refundOrder = orderRefundController.controller.findByUuid(refundParam.get("out_refund_no")).get();
        refundOrder.setRefundStatus(RefundStatus.SUCCESS);
        refundOrder.save();

        E order = repository.findByUuid(refundParam.get("out_trade_no"));
        order.setPaymentStatus(4);
        order.save();

        return "<xml><return_code><![CDATA[SUCCESS]]></return_code><return_msg><![CDATA[OK]]></return_msg></xml>";
    }

    /**
     * AES-256-ECB(PKCS7Padding)解密
     * @param secretInfo 秘文
     * @param rawKey 商户的秘钥
     */
    public static String aesDecrypt(String secretInfo, String rawKey) throws UnhandledException {
        try {
            SecretKeySpec key = new SecretKeySpec(DigestUtils.md5Hex(getContentBytes(rawKey, "utf-8")).toLowerCase().getBytes(), "AES");
            Security.addProvider(new BouncyCastleProvider());
            Cipher cipher = Cipher.getInstance("AES/ECB/PKCS5Padding", "BC");
            cipher.init(Cipher.DECRYPT_MODE, key);
            return new String(cipher.doFinal(Base64.getDecoder().decode(secretInfo)));
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private static byte[] getContentBytes(String content, String charset) {
        if (charset == null || charset.isEmpty()) {
            return content.getBytes();
        }
        try {
            return content.getBytes(charset);
        } catch (UnsupportedEncodingException e) {
            throw new RuntimeException("MD5签名过程中出现错误" + charset);
        }
    }

    /**
     * 微信公众号支付回调
     * @param request 请求体
     * @return 状态码
     */
    @Post
    public String mpPayCallback(HttpServletRequest request) throws Exception {
        return weiXinPayCallback(request, PaymentPlatform.MP_WXPAY);
    }

    /**
     * 微信小程序支付回调
     * @param request 请求体
     * @return 状态码
     */
    @Post
    public String weAppPayCallback(HttpServletRequest request) throws Exception {
        return weiXinPayCallback(request, PaymentPlatform.WE_WXPAY);
    }

    /**
     * 统一处理微信支付回调
     * @param request 请求体
     * @return 状态码
     */
    @Post
    public String weiXinPayCallback(HttpServletRequest request, PaymentPlatform platform) throws Exception {
        com.jemmy.framework.utils.request.RequestParam requestParam = new com.jemmy.framework.utils.request.RequestParam(request);

        Map<String, String> param = WXPayUtil.xmlToMap(requestParam.getXmlParams());

        if (!param.get("appid").equals(platform.equals(PaymentPlatform.WE_WXPAY) ? WxConfig.weAppId : WxConfig.mpAppId)) {
            throw OrderException.wxPay("Appid does not match");
        }

        String out_trade_no = param.get("out_trade_no");
        String openid = param.get("openid");

        E order = repository.findByUuid(out_trade_no);

        if (order == null) {
            throw OrderException.wxPay("Order does not exist");
        }

        if (!param.get("result_code").equals("SUCCESS")) {
            // 支付失败状态
            order.setPaymentStatus(3);
            // 保存
            controller.onlySave(order);
            // 抛出
            throw OrderException.wxPay(order, "Sign verification failed");
        }

        // 已支付状态
        order.setPaymentStatus(1);
        // 支付时间
        order.setPaymentDate(new Date());
        // 写入支付平台订单号
        order.setPlatformNumber(param.get("transaction_id"));
        // 写入支付平台
        order.setPaymentPlatform(platform);

        // 判断 Sign 校验是否相同
//        if (!order.getSign().equals(param.get("sign"))) {
//            throw OrderException.wxPay(order, "Sign verification failed");
//        }

        // 判断 用户 openid 是否相同
//        if (!(type.equals("weApp") ? order.getUser().getWxOpenid().equals(openid) : order.getUser().getMpOpenid().equals(openid))) {
//            throw OrderException.wxPay(order, "Openid does not match");
//        }

        // 触发后置事件
        this.after(order);

        // 处理分账
        if (order.isSharing()) {
            orderSharingController.record(new OrderSharing(this.getEntity().getSimpleName(), order.getUuid(), PaymentPlatform.WXPAY, order.getPlatformNumber(), this.sharingBefore(order)));
        }

        // 处理支付成功事件
        this.paymentSuccess(order);

        // 保存
        controller.save(order);

        return "<xml><return_code><![CDATA[SUCCESS]]></return_code><return_msg><![CDATA[OK]]></return_msg></xml>";
    }


    // ----------  支付宝支付  ----------
    @Post(title = "创建支付宝H5支付")
    public Result<?> createH5AliPay(@AutoParam(type = AutoParamType.ID_TO_ENTITY) E order, @AutoParam(required = false) String return_url) throws AlipayApiException {
        return aliPayController.createH5Pay(order, return_url);
    }

    @Post(title = "支付宝H5支付回调")
    public String aliPayH5Callback(@AutoParam(type = AutoParamType.JSON) JemmyJson json) throws AlipayApiException, OrderException {
        Map<String, String> params = new HashMap<>();

        json.forEach((key, value) -> {
            if (value instanceof String) {
                params.put(key, (String) value);
            }
        });

        boolean signVerified = AlipaySignature.rsaCheckV1(params, AliPayConfig.ALIPAY_PUBLIC_KEY, AliPayConfig.CHARSET, AliPayConfig.SIGN_TYPE);

        if (!signVerified) {
            throw OrderException.alipay("Sign verification failed");
        }

        String out_trade_no = params.get("out_trade_no");

        E order = repository.findByUuid(out_trade_no);

        if (order == null) {
            throw OrderException.alipay("Order does not exist");
        }

        if (!params.get("trade_status").equals("TRADE_SUCCESS")) {
            // 支付失败状态
            order.setPaymentStatus(3);
            // 保存
            controller.onlySave(order);
            // 抛出
            throw OrderException.alipay(order, "Order payment failure");
        }

        // 已支付状态
        order.setPaymentStatus(1);
        // 支付时间
        order.setPaymentDate(new Date());
        // 写入支付平台订单号
        order.setPlatformNumber(params.get("trade_no"));
        // 写入支付平台
        order.setPaymentPlatform(PaymentPlatform.ALIPAY);

        // 触发后置事件
        this.after(order);

        // 处理分账
        if (order.isSharing()) {
            orderSharingController.record(new OrderSharing(this.getEntity().getSimpleName(), order.getUuid(), PaymentPlatform.ALIPAY, order.getPlatformNumber(), this.sharingBefore(order)));
        }

        // 处理支付成功事件
        this.paymentSuccess(order);

        // 保存
        controller.save(order);

        return "success";
    }

    /**
     * 保存订单实体
     * @param order 订单实体
     * @return 订单实体
     */
    public Result<E> saveOrder(E order) {

        // 初始化
        order.setIp(IpUtil.getIpAddr());
        order.setPaymentStatus(0);
        order.setOrderNumber(this.getOrderNumber());

        return controller.callbackSave(order);
    }

    /**
     * 分账
     */
    public void profitSharing(E order) {
        if (!order.isSharing()) {
            return;
        }

        OrderSharing sharing = orderSharingController.findByEntityAndOrderId(this.getEntity().getSimpleName(), order.getUuid()).get();

        if (!sharing.getSharingStatus().equals(SharingStatus.FREEZE)) {
            return;
        }

        List<Sharing> sharingList = sharing.getSharingList();

        if (sharingList == null || sharingList.isEmpty()) {
            return;
        }

        try {
            switch (order.getPaymentPlatform()) {
                case WXPAY:
                    PayUtils.profitSharing(WxConfig.mpAppId, order.getPlatformNumber(), sharing.getUuid(), sharingList).throwout();
                    break;
                case ALIPAY:
                    AliPayController.profitSharing(sharing, sharingList).throwout();
                    break;
            }
        } catch (ResultException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        // 写入分账状态
        sharing.setSharingStatus(SharingStatus.ARRIVAL);

        // 触发分账后置事件
        this.sharingAfter(order, sharing);

        // 保存
        orderSharingController.controller.onlySave(sharing);
    }

    /**
     * 获取订单号
     * @return 订单号
     */
    public String getOrderNumber() {
        StringBuilder number = new StringBuilder(prefix);

        // 当前时间
        number.append(formatter.format(new Date()));

        // 4 位随机大写字母
        for (int i = 0; i < 4; i++) {
            number.append((char) (Math.random() * 26 + 'A'));
        }

        return number.toString();
    }

    public List<Double> getChartData() {
        List<?> list = controller.query("select DATE_FORMAT(created_date, \"%Y-%m-%d\"), sum(price) from " + this.table + " where payment_status = 1 and DATE_SUB(CURDATE(), INTERVAL 30 DAY) <= date(created_date) GROUP BY DATE_FORMAT(created_date, \"%Y-%m-%d\")");

        List<Double> dates = new ArrayList<>();

        Calendar c = Calendar.getInstance();
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");

        for (int i = 0 ; i < 30; i++, c.add(Calendar.DATE, -1)) {
            String date = sdf.format(c.getTime());

            double q = 0;

            for (Object row : list) {
                Object[] item = (Object[]) row;

                if (item[0].equals(date) && item[1] != null) {

                    Object v = item[1];

                    if (v instanceof Double) {
                        q = ((Double) v) / 100;
                    } else {
                        q = ((BigDecimal) v).doubleValue() / 100;
                    }

                }
            }

            // 从第 0 位添加
            dates.add(0, q);
        }

        return dates;
    }

    public Long getTodayAmount() {
        return statistics.getValueByDayBefore(0);
    }

    public Long getYesterdayAmount() {
        return statistics.getValueByDayBefore(1);
    }

    public Long getTotalAmountByUser(User user) {
        return statistics.getValueByField("price", user.getUuid());
    }

    public void paymentSuccess(E order) {
        expenseRecordController.saveRecord(order);
    }

    private String getCallbackUrl(String name) {
        return String.format("%s/WebAPI/%s/%s", Setting.DOMAIN, getEntity().getSimpleName(), name);
    }
}
