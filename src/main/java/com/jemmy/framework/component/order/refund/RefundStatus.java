package com.jemmy.framework.component.order.refund;

import com.jemmy.framework.auto.page.annotation.field.Title;
import lombok.Getter;

@Getter
public enum RefundStatus {

    // 待审核
    REVIEW("待审核"),
    // 退款中
    REFUNDING("退款中"),
    // 退款成功
    SUCCESS("退款成功"),
    // 退款失败
    FAIL("退款失败");

    @Title
    private final String title;

    RefundStatus(String title) {
        this.title = title;
    }

}
