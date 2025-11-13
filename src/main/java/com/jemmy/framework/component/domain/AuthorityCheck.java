package com.jemmy.framework.component.domain;

import java.lang.annotation.*;

@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface AuthorityCheck {

    HostAuthority.HostAuthorityEnum value();

}
