package com.jemmy.framework.component.weixin;

import com.jemmy.framework.component.json.JemmyJson;
import com.jemmy.framework.component.resources.image.ResourceImage;
import com.jemmy.framework.component.weixin.access_token.AccessTokenInt;
import com.jemmy.framework.exception.ResultException;
import com.jemmy.framework.utils.request.Request;
import com.jemmy.framework.utils.request.RequestResult;
import com.jemmy.framework.utils.result.Result;

import java.util.HashMap;
import java.util.Map;

public class WxUtils {

    private static final Map<Integer, String> labelMap = new HashMap<>() {{
        put(10001, "广告");
        put(20001, "时政");
        put(20002, "色情");
        put(20003, "辱骂");
        put(20006, "违法犯罪");
        put(20008, "欺诈");
        put(20012, "低俗");
        put(20013, "版权");
    }};

    public static final Request request = new Request("errcode", 0, "errmsg", "result");

    public static void checkString(String content, String openid) {
        Map<String, Object> param = new HashMap<>();

        param.put("content", content);
        param.put("version", 2);
        param.put("scene", 3);
        param.put("openid", openid);

        RequestResult result = request.post("https://api.weixin.qq.com/wxa/msg_sec_check?access_token=" + AccessTokenInt.WE.get(), param);

        if (result.isBlank()) {
            throw new ResultException(result.toStatus());
        }

        JemmyJson resultJson = result.toJson();

        if (!resultJson.getString("suggest").equals("pass")) {
            String label = null;

            if (labelMap.containsKey(resultJson.getInteger("label"))) {
                label = labelMap.get(resultJson.getInteger("label"));
            }

            throw new ResultException(Result.HTTP203("文本内容含有违法违规内容：" + (label != null ? label : "其他违规内容")));
        }
    }

    public static void checkImage(ResourceImage image, String openid) {
        Map<String, Object> imageCheckParam = new HashMap<>();

        imageCheckParam.put("media_url", image.getUrl());
        imageCheckParam.put("media_type", 2);
        imageCheckParam.put("version", 2);
        imageCheckParam.put("scene", 3);
        imageCheckParam.put("openid", openid);

        RequestResult result = Request.of().post("https://api.weixin.qq.com/wxa/media_check_async?access_token=" + AccessTokenInt.WE.get(), imageCheckParam);

        JemmyJson imageCheckJson = result.toJson();

        if (imageCheckJson.getInteger("errcode") != 0) {
            throw new ResultException(Result.HTTP400(imageCheckJson.getString("errmsg")));
        }

        image.setTrace(imageCheckJson.getString("trace_id"));
        image.save();
    }
}
