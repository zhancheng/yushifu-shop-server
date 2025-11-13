package com.jemmy.framework.component.weixin;

import com.jemmy.framework.component.json.JemmyJson;
import com.jemmy.framework.component.weixin.access_token.AccessTokenInt;
import com.jemmy.framework.exception.ResultException;
import com.jemmy.framework.utils.request.Request;
import com.jemmy.framework.utils.request.RequestResult;

import java.net.URI;
import java.net.http.HttpRequest;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;

public class WeAppController {

    public static void delivery(String platformNumber, String expressNumber) {
        Request request = new Request();

        var map = new JemmyJson();

        map.put("order_key", new HashMap<>() {
            {
                put("order_number_type", 2);
                put("transaction_id", platformNumber);
            }
        });
        map.put("logistics_type", 1);
        map.put("delivery_mode", 1);
        map.put("shipping_list", new ArrayList<>() {
            {
                add(new HashMap<>() {
                    {
                        put("tracking_no", expressNumber);
                        put("express_company", "YTO");
                        put("item_desc", "商品");
                        put("contact", new HashMap<>() {
                            {
                                put("receiver_contact", "");
                            }
                        });
                    }
                });
            }
        });
        map.put("upload_time", new Date().toString());
        map.put("payer", new HashMap<>() {
            {
                put("openid", 1);
            }
        });

        var httpRequest = HttpRequest.newBuilder()
                .uri(URI.create("https://api.weixin.qq.com/wxa/sec/order/upload_shipping_info?access_token=" + AccessTokenInt.WE.get()))
                .POST(HttpRequest.BodyPublishers.ofString(map.toJSONString()))
                .build();

        RequestResult result = request.send(httpRequest);

        if (result.isBlank()) {
            throw new ResultException(result.toStatus());
        }
    }

}
