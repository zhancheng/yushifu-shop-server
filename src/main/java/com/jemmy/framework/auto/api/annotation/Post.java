package com.jemmy.framework.auto.api.annotation;

import com.jemmy.config.RequestPath;
import com.jemmy.framework.component.domain.HostAuthority;

import java.lang.annotation.*;

@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
@ApiAnnotation
public @interface Post {
    String value() default "";

    String title() default "";

    RequestPath[] path() default RequestPath.WEB;

    HostAuthority.HostAuthorityEnum hostAuthority() default HostAuthority.HostAuthorityEnum.NONE;
}
