package com.jemmy.framework.component.order.sharing;

import com.jemmy.framework.annotation.EntityAttr;
import com.jemmy.framework.annotation.FieldAttr;
import com.jemmy.framework.auto.page.annotation.field.TableAttr;
import com.jemmy.framework.component.order.PaymentPlatform;
import com.jemmy.framework.component.weixin.wxpay.entity.Sharing;
import com.jemmy.framework.controller.EntityKey;
import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@Entity
@EntityAttr("订单分账")
public class OrderSharing extends EntityKey {

    @FieldAttr("实体")
    private String entity;

    @FieldAttr("订单ID")
    @TableAttr(width = 400)
    private String orderId;

    @FieldAttr("支付平台")
    private PaymentPlatform paymentPlatform;

    @FieldAttr("支付平台订单号")
    @TableAttr(width = 400)
    private String platformOrderId;

    @FieldAttr("分账状态")
    private SharingStatus sharingStatus = SharingStatus.FREEZE;

    @Convert(converter = SharingConverter.class)
    @Column(columnDefinition = "text")
    @FieldAttr("分账详情")
    @TableAttr(disable = true)
    private List<Sharing> sharingList;

    public OrderSharing() {
    }

    public OrderSharing(String entity, String orderId, PaymentPlatform paymentPlatform, String platformOrderId, List<Sharing> sharingList) {
        this.entity = entity;
        this.orderId = orderId;
        this.paymentPlatform = paymentPlatform;
        this.platformOrderId = platformOrderId;
        this.sharingList = sharingList;
    }
}
