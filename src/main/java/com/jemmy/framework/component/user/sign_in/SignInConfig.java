package com.jemmy.framework.component.user.sign_in;

import com.jemmy.framework.annotation.FieldAttr;
import com.jemmy.framework.auto.config.AutoConfig;
import com.jemmy.framework.auto.config.MenuType;
import com.jemmy.framework.auto.page.annotation.StepAttr;
import com.jemmy.framework.auto.processor.FieldProcessor;

@AutoConfig(value = "签到配置", menu = MenuType.SETTING, menus = "功能配置")
public class SignInConfig {

    @StepAttr(title = "签到奖励积分规则", prompt = "例：2n，n表示天数，即2*n天。支持2n、n+2、2等规则（2可为任意数字）")
    @FieldAttr("规则")
    @FieldProcessor(match = SignInBonusPointsMatchProcessor.class)
    public static String bonusPoints = "1n";

}
