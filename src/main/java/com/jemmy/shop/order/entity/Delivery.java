package com.jemmy.shop.order.entity;

import com.jemmy.framework.annotation.FieldAttr;
import com.jemmy.framework.auto.page.type.select.SelectField;
import com.jemmy.framework.component.order.substance.delivery.DeliveryCompany;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class Delivery {

    @FieldAttr(value = "快递单号", required = true)
    private String expressNumber;

    @FieldAttr(value = "快递公司", required = true)
    @SelectField
    private DeliveryCompany expressCompany;

}
