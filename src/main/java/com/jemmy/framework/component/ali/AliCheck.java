package com.jemmy.framework.component.ali;

import com.aliyun.green20220302.Client;
import com.aliyun.green20220302.models.TextModerationRequest;
import com.aliyun.green20220302.models.TextModerationResponse;
import com.aliyun.green20220302.models.TextModerationResponseBody;
import com.jemmy.config.AliConfig;
import com.jemmy.framework.component.json.JemmyJson;
import com.jemmy.framework.exception.ResultException;
import com.jemmy.framework.utils.ClassUtils;
import com.jemmy.framework.utils.result.Result;

public class AliCheck {

    public static Client createClient() {
        // 工程代码泄露可能会导致 AccessKey 泄露，并威胁账号下所有资源的安全性。以下代码示例仅供参考。
        // 建议使用更安全的 STS 方式，更多鉴权访问方式请参见：https://help.aliyun.com/document_detail/378657.html。
        com.aliyun.teaopenapi.models.Config config = new com.aliyun.teaopenapi.models.Config()
                // 必填，请确保代码运行环境设置了环境变量 ALIBABA_CLOUD_ACCESS_KEY_ID。
                .setAccessKeyId(AliConfig.ACCESS_KEY_ID)
                // 必填，请确保代码运行环境设置了环境变量 ALIBABA_CLOUD_ACCESS_KEY_SECRET。
                .setAccessKeySecret(AliConfig.ACCESS_KEY_SECRET);
        // Endpoint 请参考 https://api.aliyun.com/product/Green
        config.endpoint = "green-cip.cn-shanghai.aliyuncs.com";

        try {
            return new Client(config);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public static String text(String content) {
        Client client = createClient();
        TextModerationRequest textModerationRequest = new TextModerationRequest();
        com.aliyun.teautil.models.RuntimeOptions runtime = new com.aliyun.teautil.models.RuntimeOptions();

        try {
            textModerationRequest.setService("comment_detection");
            textModerationRequest.setServiceParameters("{\"content\":\"" + content + "\"}");
            TextModerationResponse response = client.textModerationWithOptions(textModerationRequest, runtime);

            if (response.statusCode != 200) {
                throw new ResultException(Result.HTTP400("阿里云文本审核调用失败：HTTP " + response.statusCode));
            }

            TextModerationResponseBody body = response.getBody();

            if (body.getCode() != 200) {
                throw new ResultException(Result.HTTP400("阿里云文本审核调用失败：" + body.getMessage()));
            }

            var data = body.getData();

            if (ClassUtils.isExist(data) && ClassUtils.isExist(data.reason)) {
                return JemmyJson.toJemmyJson(data.reason).getString("riskTips");
            }

            return "";
        } catch (Exception _error) {
            throw new RuntimeException(_error);
        }
    }
}
