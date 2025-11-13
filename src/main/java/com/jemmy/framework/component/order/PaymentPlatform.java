package com.jemmy.framework.component.order;

import com.jemmy.framework.auto.page.annotation.field.Title;
import lombok.Getter;

@Getter
public enum PaymentPlatform {

    POINT("积分支付"),
    WXPAY("微信支付"),
    ALIPAY("支付宝支付"),
    UNIONPAY("银联支付"),
    APPLEPAY("Apple Pay"),
    CREDITCARD("信用卡支付"),
    MP_WXPAY("微信公众号支付"),
    WE_WXPAY("微信小程序支付");

    @Title
    private final String title;

    PaymentPlatform(String title) {
        this.title = title;
    }

}
