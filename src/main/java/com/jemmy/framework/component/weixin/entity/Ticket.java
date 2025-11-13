package com.jemmy.framework.component.weixin.entity;

import com.jemmy.framework.component.weixin.WxUrl;
import com.jemmy.framework.component.weixin.access_token.AccessTokenInt;
import com.jemmy.framework.exception.ResultException;
import com.jemmy.framework.utils.StringUtils;
import com.jemmy.framework.utils.request.Request;
import com.jemmy.framework.utils.request.RequestResult;
import com.jemmy.framework.utils.request.Uri;

import java.net.http.HttpRequest;
import java.util.Date;

public class Ticket {

    private static final Request request = new Request("errcode", 0, "errmsg");

    private static String mp_ticket;
    private static String we_ticket;

    private static Date mp_update;
    private static Date we_update;

    public static String get(String type) {
        if (!check(type)) send(type);
        // 返回 ticket
        return type.equals("MP") ? mp_ticket : we_ticket;
    }

    private static void send(String type) {
        var httpRequest = HttpRequest.newBuilder()
                .uri(Uri.of(WxUrl.GET_TICKET).setParam("access_token", type.equals("mp") ? AccessTokenInt.MP.get() : AccessTokenInt.WE.get()).setParam("type", "jsapi").build())
                .GET()
                .build();

        RequestResult result = request.send(httpRequest);

        if (result.isBlank()) {
            throw new ResultException(result.toStatus());
        }

        if (type.equals("MP")) {
            mp_ticket = result.toJson().get("ticket");
            mp_update = new Date();
        } else {
            we_ticket = result.toJson().get("ticket");
            we_update = new Date();
        }
    }

    private static Boolean check(String type) {
        if (type.equals("MP")) {
            if (StringUtils.isBlank(mp_ticket)) {
                return false;
            }
        } else {
            if (StringUtils.isBlank(we_ticket)) {
                return false;
            }
        }

        return (type.equals("MP") ? mp_update : we_update).getTime() > (new Date().getTime() - 7200 * 1000);
    }
}
