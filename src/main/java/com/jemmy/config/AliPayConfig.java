package com.jemmy.config;

import com.jemmy.framework.auto.config.AutoConfig;
import com.jemmy.framework.auto.config.MenuType;

@AutoConfig(value = "支付宝支付配置", menu = MenuType.SETTING)
public interface AliPayConfig {

    String APPID = "";

    String ALIPAY_PUBLIC_KEY = "";

    String PUBLIC_KEY = "";

    String PRIVATE_KEY = "";

    String GATEWAY_URL = "https://openapi.alipay.com/gateway.do";

    String CHARSET = "UTF-8";

    String SIGN_TYPE = "RSA2";
}
