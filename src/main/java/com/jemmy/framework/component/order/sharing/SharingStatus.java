package com.jemmy.framework.component.order.sharing;

import com.jemmy.framework.auto.page.annotation.field.Title;
import lombok.Getter;

@Getter
public enum SharingStatus {

    // 分销佣金冻结
    FREEZE("冻结"),

    // 分销佣金已到账
    ARRIVAL("已到账"),

    // 分销佣金退款
    REFUND("退款"),;

    @Title
    private final String title;

    SharingStatus(String title) {
        this.title = title;
    }

}
