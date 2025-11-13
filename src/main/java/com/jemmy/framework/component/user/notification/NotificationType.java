package com.jemmy.framework.component.user.notification;

import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;

import java.util.HashMap;
import java.util.Map;

@Getter
public enum NotificationType {

    INFO("消息通知", "info"),
    SUBSTANCE_ORDER_DELIVERY("发货通知", "delivery");

    private final String title;

    private final String icon;

    NotificationType(String title, String icon) {
        this.title = title;
        this.icon = icon;
    }

    @JsonValue
    public Map<String, Object> getType() {
        return new HashMap<>() {
            {
                put("name", name());
                put("title", title);
                put("icon", icon);
            }
        };
    }
}
