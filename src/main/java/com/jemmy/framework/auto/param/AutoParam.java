package com.jemmy.framework.auto.param;

import java.lang.annotation.*;

@Target({ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface AutoParam {

    /** 指定参数名 */
    String value() default "";

    /** 是否必传 */
    boolean required() default true;

    /** 参数默认值 */
    String defaults() default "";

    /** 参数名称（一般用与接口文档生成） */
    String title() default "";

    /** 参数获取途径 */
    ParamMethod method() default ParamMethod.BODY;

    /** 参数获取类型 */
    AutoParamType type() default AutoParamType.AUTO;

    /** 匹配数据，用于判断是否包含相关值 */
    String[] matching() default {};

    /** 参数校验处理 */
    Class<? extends ParamVerify> verify() default ParamVerify.class;

    /** 是否为帐号实体，将通过请求头校验 Token */
    boolean account() default false;
}
