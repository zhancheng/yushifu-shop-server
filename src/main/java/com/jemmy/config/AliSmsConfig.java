package com.jemmy.config;

import com.jemmy.framework.annotation.FieldAttr;
import com.jemmy.framework.auto.config.AutoConfig;
import com.jemmy.framework.auto.config.MenuType;

@AutoConfig(value = "阿里云短信服务配置", menu = MenuType.SETTING, init = true)
public class AliSmsConfig {

    @FieldAttr(value = "签名", required = true)
    public static String signName = "";

    @FieldAttr(value = "模板", required = true)
    public static String templateCode = "";

    @FieldAttr(value = "AccessKey", required = true)
    public static String accessKeyId = "";

    @FieldAttr(value = "AccessSecret", required = true)
    public static String accessKeySecret = "";

}
