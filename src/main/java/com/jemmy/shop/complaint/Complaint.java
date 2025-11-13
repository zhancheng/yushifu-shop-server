package com.jemmy.shop.complaint;

import com.jemmy.framework.annotation.EntityAttr;
import com.jemmy.framework.annotation.FieldAttr;
import com.jemmy.framework.auto.page.type.select.SelectField;
import com.jemmy.framework.controller.EntityKey;
import com.jemmy.framework.user.User;
import jakarta.persistence.ManyToOne;
import lombok.Getter;
import lombok.Setter;

import jakarta.persistence.Entity;
import jakarta.persistence.OneToOne;

@Getter
@Setter
@Entity
@EntityAttr("投诉")
public class Complaint extends EntityKey {

    @FieldAttr("类型")
    @SelectField(fixed = { "订单问题", "商品问题", "建议", "其他" })
    private Integer type;

    @FieldAttr("内容")
    private String content;

    @ManyToOne
    @FieldAttr("用户")
    private User user;

}
