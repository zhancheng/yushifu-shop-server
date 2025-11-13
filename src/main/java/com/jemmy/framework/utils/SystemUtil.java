package com.jemmy.framework.utils;

import org.springframework.core.env.Environment;

public class SystemUtil {

    /**
     * 获取项目名称
     */
    public static String getApplicationName() {
        Environment environment = SpringBeanUtils.getBean(Environment.class);
        return environment.getProperty("application.name");
    }

}
