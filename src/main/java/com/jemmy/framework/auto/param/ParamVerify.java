package com.jemmy.framework.auto.param;

import jakarta.servlet.http.HttpServletRequest;

public interface ParamVerify {

    default void after(Object value, HttpServletRequest request) {

    }
}
