package com.jemmy.framework.component.order.substance.message;

import com.jemmy.framework.controller.EntityKey;
import jakarta.persistence.Entity;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
@Entity
public class OrderMessage extends EntityKey {

    private String message;

    public OrderMessage() {
    }

    public OrderMessage(String message) {
        this.message = message;
    }

    public static OrderMessage of(String message) {
        return new OrderMessage(message).save();
    }
}
