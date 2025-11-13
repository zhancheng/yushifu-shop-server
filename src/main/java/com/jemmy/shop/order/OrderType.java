package com.jemmy.shop.order;

import com.jemmy.framework.auto.page.annotation.field.Title;
import lombok.Getter;

@Getter
public enum OrderType {

    GOODS("商品"),
    VIRTUAL_GOODS("虚拟商品");

    @Title
    private final String name;

    OrderType(String name) {
        this.name = name;
    }

}
