package com.jemmy.shop.specification;

import com.jemmy.framework.annotation.FieldAttr;
import com.jemmy.framework.auto.page.type.FieldType;
import com.jemmy.framework.controller.EntityKey;
import lombok.Getter;
import lombok.Setter;

import jakarta.persistence.Entity;

@Getter
@Setter
@Entity
public class GoodsSpecification extends EntityKey {

    @FieldAttr("种类")
    private String category;

    @FieldAttr(value = "名称", required = true)
    private String title;

    @FieldAttr(value = "加价", type = FieldType.Price)
    private Integer price = 0;

    @FieldAttr("加积分")
    private Long points = 0L;

    @FieldAttr(value = "库存数量", required = true)
    private Integer stock;

}
