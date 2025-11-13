package com.jemmy.framework.controller.plusin.backup;

import java.lang.annotation.*;

@Documented
@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
public @interface Backup {

    // 备份策略，默认全层级备份
    BackupStrategy strategy() default BackupStrategy.ALL;

}
