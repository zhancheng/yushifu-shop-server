package com.jemmy.shop.label;

import com.jemmy.framework.annotation.EntityAttr;
import com.jemmy.framework.annotation.FieldAttr;
import com.jemmy.framework.auto.page.annotation.field.Title;
import com.jemmy.framework.controller.EntityKey;
import lombok.Getter;
import lombok.Setter;

import jakarta.persistence.Entity;

@Getter
@Setter
@Entity
@EntityAttr("标签")
public class Label extends EntityKey {

    @Title
    @FieldAttr(value = "名称", required = true)
    private String title;

    @FieldAttr("排序（从小到大）")
    private Integer sort;

    @FieldAttr("启禁用")
    private Boolean enable;

}
