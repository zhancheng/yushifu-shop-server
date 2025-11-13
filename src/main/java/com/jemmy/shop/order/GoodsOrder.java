package com.jemmy.shop.order;

import com.jemmy.framework.annotation.EntityAttr;
import com.jemmy.framework.annotation.FieldAttr;
import com.jemmy.framework.auto.page.annotation.field.TableAttr;
import com.jemmy.framework.auto.page.type.select.SelectField;
import com.jemmy.framework.component.order.substance.SubstanceOrder;
import com.jemmy.framework.controller.plusin.backup.Backup;
import com.jemmy.framework.user.User;
import lombok.Getter;
import lombok.Setter;

import jakarta.persistence.*;
import java.util.List;

@Getter
@Setter
@Entity
@EntityAttr("商品订单")
public class GoodsOrder extends SubstanceOrder<User> {

    @TableAttr(sequence = 11)
    @SelectField
    @FieldAttr(value = "订单类型", filter = true)
    private OrderType orderType;

    @Backup
    @OneToMany
    @FieldAttr("商品列表")
    private List<GoodsItem> goodsItems;

}