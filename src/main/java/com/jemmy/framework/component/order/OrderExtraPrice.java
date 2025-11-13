package com.jemmy.framework.component.order;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class OrderExtraPrice {

    private String title;

    private Integer price;

    private String description;

    public OrderExtraPrice(String title, Integer price, String description) {
        this.title = title;
        this.price = price;
        this.description = description;
    }

    public OrderExtraPrice(String title, Integer price) {
        this.title = title;
        this.price = price;
    }

    public OrderExtraPrice() {
    }
}
