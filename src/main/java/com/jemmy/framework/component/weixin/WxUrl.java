package com.jemmy.framework.component.weixin;

public interface WxUrl {
    String code2Session = "https://api.weixin.qq.com/sns/jscode2session";

    String wxacodeunlimit = "https://api.weixin.qq.com/wxa/getwxacodeunlimit";

    String token = "https://api.weixin.qq.com/cgi-bin/token";

    String mpAccessToken = "https://api.weixin.qq.com/sns/oauth2/access_token";

    String mpUserInfo = "https://api.weixin.qq.com/sns/userinfo";

    String createQrcode = "https://api.weixin.qq.com/cgi-bin/qrcode/create";

    // jsapi_ticket
    String GET_TICKET = "https://api.weixin.qq.com/cgi-bin/ticket/getticket";

    // 小程序订阅消息
    String weMessage = "https://api.weixin.qq.com/cgi-bin/message/subscribe/send";
}
