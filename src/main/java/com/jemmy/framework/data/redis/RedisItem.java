package com.jemmy.framework.data.redis;

public class RedisItem<T> {

    private T value;

    private final Long date = System.currentTimeMillis();

    private Long expire;

    public RedisItem() {
    }

    public RedisItem(T value) {
        this.value = value;
    }

    public RedisItem(T value, Long expire) {
        this.value = value;
        this.expire = expire;
    }

    public T getValue() {
        return value;
    }

    public void setValue(T value) {
        this.value = value;
    }

    public Long getDate() {
        return date;
    }

    public Long getExpire() {
        return expire;
    }

    public void setExpire(Long expire) {
        this.expire = expire;
    }
}
