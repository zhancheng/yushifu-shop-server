package com.jemmy.framework.component.order.substance.delivery;

import com.jemmy.framework.annotation.EntityAttr;
import com.jemmy.framework.annotation.FieldAttr;
import com.jemmy.framework.auto.page.annotation.field.Title;
import com.jemmy.framework.controller.EntityKey;
import jakarta.persistence.Entity;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@EntityAttr("快递公司")
public class DeliveryCompany extends EntityKey {

    @FieldAttr("快递公司ID")
    private String deliveryId;

    @Title
    @FieldAttr("快递公司名称")
    private String deliveryName;

    public DeliveryCompany() {
    }

    public DeliveryCompany(String deliveryId, String deliveryName) {
        this.deliveryId = deliveryId;
        this.deliveryName = deliveryName;
    }

}
