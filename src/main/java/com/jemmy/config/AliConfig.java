package com.jemmy.config;

import com.jemmy.framework.annotation.FieldAttr;

public class AliConfig {

    @FieldAttr(value = "AccessKey", required = true)
    public static String ACCESS_KEY_ID = "";

    @FieldAttr(value = "AccessSecret", required = true)
    public static String ACCESS_KEY_SECRET = "";

}
