package com.jemmy.framework.component.order.substance.postage;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.jemmy.framework.annotation.FieldAttr;
import com.jemmy.framework.auto.page.annotation.field.CreateAttr;
import com.jemmy.framework.auto.page.annotation.field.TableAttr;
import com.jemmy.framework.auto.page.annotation.field.Title;
import com.jemmy.framework.auto.page.type.FieldType;
import com.jemmy.framework.auto.page.type.select.SelectField;
import com.jemmy.framework.component.order.PaymentPlatform;
import com.jemmy.framework.controller.EntityKey;
import jakarta.persistence.Entity;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

@Getter
@Setter
@Entity
public class PostageOrder extends EntityKey {

    @Title
    @FieldAttr(value = "运费", type = FieldType.Price)
    private int postage = 0;

    @Title
    @FieldAttr("支付状态")
    @SelectField(fixed = {"UNWANTED:无需支付", "UNFINISHED:未支付", "FINISHED:已支付"})
    private String paymentStatus;

    @FieldAttr("支付平台")
    private PaymentPlatform paymentPlatform;

    @FieldAttr(value = "支付平台订单号", search = true)
    @TableAttr(width = 300)
    private String platformNumber;

    @FieldAttr("支付时间")
    @TableAttr(width = 210)
    @CreateAttr(disable = true)
    @JsonFormat(pattern="yyyy-MM-dd HH:mm:ss")
    private Date paymentDate;

}
