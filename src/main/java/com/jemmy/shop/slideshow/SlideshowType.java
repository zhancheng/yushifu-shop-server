package com.jemmy.shop.slideshow;

import com.jemmy.framework.auto.page.annotation.field.Title;
import lombok.Getter;

@Getter
public enum SlideshowType {

    INDEX("首页轮播图 (5:2)"),
    INDEX_BANNER("首页横幅 (8:1)"),
    POINTS_CONVERSION("积分转换 (3:2)"),
    POINTS_CONVERSION_STEP("积分转换步骤"),
    MEMBER_ACTIVITY("会员活动 (5:2)");

    @Title
    private final String title;

    SlideshowType(String title) {
        this.title = title;
    }

}
