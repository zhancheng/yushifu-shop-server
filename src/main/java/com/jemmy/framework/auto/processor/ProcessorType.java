package com.jemmy.framework.auto.processor;

import lombok.Getter;
import lombok.Setter;

@Getter
public enum ProcessorType {
    PHONE("phone"),
    PRICE("price"),
    NONE("none");

    ProcessorType(String name) {
        this.name = name;
    }

    private final String name;

}
