package com.jemmy.framework.component.promote.config;

import com.jemmy.framework.annotation.FieldAttr;
import com.jemmy.framework.auto.config.AutoConfig;
import com.jemmy.framework.auto.config.MenuType;
import com.jemmy.framework.auto.page.annotation.field.CreateAttr;
import com.jemmy.framework.auto.page.type.FieldType;

import java.util.List;

@AutoConfig(value = "推广配置", web = true, menu = MenuType.DATA, menus = "推广管理", authority = "Promote")
public class PromoteConfig {
    @FieldAttr("等级收益比例列表")
    public static List<PromoteGrade> grade;

    @FieldAttr("有效期（单位：天）")
    public static Integer expiration;

    @FieldAttr("抢客")
    public static Boolean seize;

    @FieldAttr("推广规则")
    @CreateAttr(type = FieldType.RichText)
    public static String rule;
}
