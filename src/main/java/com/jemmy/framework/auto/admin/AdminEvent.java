package com.jemmy.framework.auto.admin;

public interface AdminEvent<E> {

    default void beforeChangeField(E entity, String field, Object value) {}

    default void afterChangeField(E entity, String field, Object value) {}

}
