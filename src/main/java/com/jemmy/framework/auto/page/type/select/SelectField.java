package com.jemmy.framework.auto.page.type.select;

import com.jemmy.framework.controller.JpaController;
import com.jemmy.framework.utils.request.RequestTemplate;
import com.jemmy.framework.utils.value.StringListValue;

import java.lang.annotation.*;

@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface SelectField {
    String field() default "";

    String value() default "";

    String[] fixed() default {};

    Class<? extends StringListValue> variable() default StringListValue.class;

    Class<? extends SelectFilter> filter() default SelectFilter.class;

    Class<? extends JpaController> controller() default JpaController.class;

    Class<? extends RequestTemplate> request() default RequestTemplate.class;
}
