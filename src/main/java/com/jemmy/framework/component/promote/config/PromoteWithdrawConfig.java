package com.jemmy.framework.component.promote.config;

import com.jemmy.framework.annotation.FieldAttr;
import com.jemmy.framework.auto.config.AutoConfig;
import com.jemmy.framework.auto.config.MenuType;
import com.jemmy.framework.auto.page.annotation.StepAttr;
import com.jemmy.framework.auto.page.annotation.field.CreateAttr;

@AutoConfig(value = "推广提现配置", web = true, menu = MenuType.DATA, menus = "推广管理", authority = "Promote")
public class PromoteWithdrawConfig {
    @FieldAttr(value = "提现最小金额（单位：分）", required = true)
    public static Integer amount;

    @FieldAttr(value = "自动审批", required = true)
    @StepAttr(name = "approve", title = "自动审批配置")
    public static Boolean approve;

    @FieldAttr(value = "自动审批上限", required = true)
    @CreateAttr(where = "&{approve} == true")
    @StepAttr(mappedBy = "approve")
    public static Integer approvalLimit;

    @FieldAttr(value = "每日提现次数", required = true)
    public static Integer frequency;
}
