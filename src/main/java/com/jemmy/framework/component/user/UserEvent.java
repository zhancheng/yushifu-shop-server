package com.jemmy.framework.component.user;

import com.jemmy.framework.component.json.JemmyJson;

public interface UserEvent<T> {

    default void beforeRegister(T entity, JemmyJson param) {};

    default void afterRegister(T entity, JemmyJson param) {};

}
