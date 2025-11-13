package com.jemmy.framework.component.weixin.access_token;

import com.jemmy.config.WxConfig;

public class AccessTokenInt {

    public static AccessToken MP = new AccessToken(WxConfig.mpAppId, WxConfig.mpSecret);

    public static AccessToken WE = new AccessToken(WxConfig.weAppId, WxConfig.weAppSecret);

    public static String getAnyOne() {
        return MP.usable() ? MP.get() : WE.get();
    }

}
