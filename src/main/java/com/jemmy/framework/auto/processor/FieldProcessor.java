package com.jemmy.framework.auto.processor;

import com.jemmy.framework.matches.FieldMatchProcessor;

import java.lang.annotation.*;

@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface FieldProcessor {

    ProcessorType type() default ProcessorType.NONE;

    // 处理匹配校验
    Class<? extends FieldMatchProcessor> match() default FieldMatchProcessor.class;

}
