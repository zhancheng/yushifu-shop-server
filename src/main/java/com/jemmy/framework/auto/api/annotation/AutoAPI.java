package com.jemmy.framework.auto.api.annotation;

import org.springframework.context.annotation.DependsOn;
import org.springframework.core.annotation.Order;
import org.springframework.web.bind.annotation.RestController;

import java.lang.annotation.*;

@Target({ ElementType.TYPE, ElementType.METHOD })
@Retention(RetentionPolicy.RUNTIME)
@Documented
@RestController
@DependsOn("SpringBeanUtils")
@Order(2)
public @interface AutoAPI {
    String value() default "";

    String title() default "";

    String token() default "";
}
