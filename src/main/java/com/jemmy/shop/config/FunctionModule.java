package com.jemmy.shop.config;

import com.jemmy.framework.annotation.FieldAttr;
import com.jemmy.framework.auto.config.AutoConfig;
import com.jemmy.framework.auto.config.MenuType;
import com.jemmy.framework.auto.page.annotation.StepAttr;

@AutoConfig(value = "功能模块", menu = MenuType.DATA, menus = "店铺管理", web = true)
public class FunctionModule {

    @StepAttr(name = "LOGIN_METHOD", title = "登录方式")
    @FieldAttr("手机验证码")
    public static boolean LOGIN_BY_PHONE = false;

    @StepAttr(mappedBy = "LOGIN_METHOD")
    @FieldAttr("用户名密码")
    public static boolean LOGIN_BY_PASSWORD = false;

}
