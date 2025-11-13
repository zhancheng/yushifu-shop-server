package com.jemmy.framework.auto.config;

import org.springframework.context.annotation.DependsOn;
import org.springframework.stereotype.Service;

import java.lang.annotation.*;

@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Documented
@Service
@DependsOn("Config")
public @interface AutoConfig {
    String value() default "";

    boolean web() default false;

    String[] menus() default "";

    // 菜单类型，默认不显示
    MenuType menu() default MenuType.NONE;

    // 是否需要初始化
    boolean init() default false;

    /** 权限 */
    String authority() default "";
}
