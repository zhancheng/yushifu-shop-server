package com.jemmy.framework.utils.value;

public class EntityValue<T> {

    private T content;

    public EntityValue() {}

    public EntityValue(T content) {
        this.content = content;
    }

    public T getContent() {
        return content;
    }

    public void setContent(T content) {
        this.content = content;
    }
}
