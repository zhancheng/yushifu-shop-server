package com.jemmy.framework.interceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.web.method.HandlerMethod;

public interface AspectInterface {

    default void before(HttpServletRequest request, HttpServletResponse response, HandlerMethod handlerMethod) {};

    default void after(Object o, ServerHttpRequest serverHttpRequest, ServerHttpResponse serverHttpResponse) {};

    default boolean filter(HttpServletRequest request) {
        return true;
    };
}
