package com.jemmy.framework.component.order.refund;

import com.jemmy.framework.annotation.EntityAttr;
import com.jemmy.framework.annotation.FieldAttr;
import com.jemmy.framework.auto.page.annotation.field.TableAttr;
import com.jemmy.framework.auto.page.type.FieldType;
import com.jemmy.framework.component.order.PaymentPlatform;
import com.jemmy.framework.controller.EntityKey;
import jakarta.persistence.Entity;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@EntityAttr("订单退款")
public class OrderRefund extends EntityKey {

    @FieldAttr(value = "退款金额", type = FieldType.Price)
    private Integer amount;

    @FieldAttr("退款状态")
    private RefundStatus refundStatus = RefundStatus.REVIEW;

    @FieldAttr("备注")
    @TableAttr(width = 400)
    private String remark;

    @FieldAttr("支付平台")
    private PaymentPlatform paymentPlatform;

    @FieldAttr("支付平台订单号")
    private String platformOrderId;

    @FieldAttr("实体")
    private String entity;

    @FieldAttr("订单ID")
    private String orderId;

    public OrderRefund() {
    }

    public OrderRefund(String entity, String orderId, Integer amount, PaymentPlatform paymentPlatform, String platformOrderId, String remark, RefundStatus refundStatus) {
        this.entity = entity;
        this.orderId = orderId;
        this.amount = amount;
        this.paymentPlatform = paymentPlatform;
        this.platformOrderId = platformOrderId;
        this.remark = remark;
        this.refundStatus = refundStatus;
    }

}
