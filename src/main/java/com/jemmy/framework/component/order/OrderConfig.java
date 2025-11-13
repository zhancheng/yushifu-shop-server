package com.jemmy.framework.component.order;

import com.jemmy.framework.annotation.FieldAttr;
import com.jemmy.framework.auto.config.AutoConfig;
import com.jemmy.framework.auto.config.MenuType;
import com.jemmy.framework.auto.config.PrivateConfig;
import com.jemmy.framework.auto.page.annotation.StepAttr;

@AutoConfig(value = "订单功能配置", menu = MenuType.SETTING, menus = "功能配置", web = true)
public class OrderConfig {

    @StepAttr(name = "ORDER", title = "订单功能管理")
    @FieldAttr("是否开启小程序购物订单")
    public static boolean weAppOrder = false;

    @PrivateConfig
    @StepAttr(mappedBy = "ORDER")
    @FieldAttr("自动接单")
    public static boolean autoAccept = false;

    @PrivateConfig
    @StepAttr(mappedBy = "ORDER")
    @FieldAttr("订单消息推送 - 企业微信机器人")
    public static String orderWeMessage = "";

    @PrivateConfig
    @StepAttr(mappedBy = "ORDER")
    @FieldAttr("订单消息推送 - 飞书机器人")
    public static String orderFsMessage = "";

    @PrivateConfig
    @StepAttr(mappedBy = "ORDER")
    @FieldAttr("订单消息推送 - 钉钉机器人")
    public static String orderDdMessage = "";

    @PrivateConfig
    @StepAttr(mappedBy = "ORDER")
    @FieldAttr("订单消息推送 - 电子邮箱")
    public static String orderEmailMessage = "";

}
