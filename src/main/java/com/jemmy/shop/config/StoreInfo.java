package com.jemmy.shop.config;

import com.jemmy.framework.annotation.FieldAttr;
import com.jemmy.framework.auto.config.AutoConfig;
import com.jemmy.framework.auto.config.MenuType;
import com.jemmy.framework.auto.page.annotation.StepAttr;
import com.jemmy.framework.auto.page.annotation.field.CreateAttr;
import com.jemmy.framework.component.location.Address;
import com.jemmy.framework.component.resources.ResourceAttr;
import com.jemmy.framework.component.resources.image.ResourceImage;

@AutoConfig(value = "商铺信息", menu = MenuType.DATA, menus = "店铺管理", web = true)
public class StoreInfo {

    @FieldAttr(value = "LOGO", required = true)
    @ResourceAttr
    public static ResourceImage logo;

    @FieldAttr(value = "店铺名称", required = true)
    public static String title;

    @FieldAttr(value = "联系人", required = true)
    public static String linkman;

    @FieldAttr(value = "联系电话", required = true)
    public static String contact;

    @FieldAttr("店铺地址")
    public static Address address;

    @StepAttr(title = "配送服务", name = "pathway")
    @FieldAttr("是否可配送")
    public static Boolean delivery;

    @StepAttr(mappedBy = "pathway")
    @FieldAttr("是否可快递")
    public static Boolean express;

    @StepAttr(mappedBy = "pathway")
    @FieldAttr("是否可自提")
    public static Boolean take;

    @StepAttr(mappedBy = "pathway")
    @FieldAttr("配送范围（单位：米）")
    @CreateAttr(where = "&{delivery} == true")
    public static Long scope;
}
