package com.jemmy.framework.component.ali.sms;

import com.aliyun.auth.credentials.Credential;
import com.aliyun.auth.credentials.provider.StaticCredentialProvider;
import com.aliyun.sdk.service.dysmsapi20170525.AsyncClient;
import com.aliyun.sdk.service.dysmsapi20170525.models.SendSmsRequest;
import com.aliyun.sdk.service.dysmsapi20170525.models.SendSmsResponse;
import com.jemmy.config.AliSmsConfig;
import com.jemmy.framework.component.message.Message;
import darabonba.core.client.ClientOverrideConfiguration;

import java.util.concurrent.CompletableFuture;

public class AliSmsController {

    private static final StaticCredentialProvider provider = StaticCredentialProvider.create(Credential.builder()
            .accessKeyId(AliSmsConfig.accessKeyId)
            .accessKeySecret(AliSmsConfig.accessKeySecret)
            .build());

    /**
     * 发送短信验证码
     * @param phone 手机号码
     * @param code 验证码
     * @return 是否发送成功
     * @throws Exception 异常
     */
    public static boolean send(String phone, String code) throws Exception {
        StaticCredentialProvider provider = StaticCredentialProvider.create(Credential.builder()
                .accessKeyId(AliSmsConfig.accessKeyId)
                .accessKeySecret(AliSmsConfig.accessKeySecret)
                .build());

        // Parameter settings for API request
        SendSmsRequest sendSmsRequest = SendSmsRequest.builder()
                .signName(AliSmsConfig.signName)
                .templateCode(AliSmsConfig.templateCode)
                .phoneNumbers(phone)
                .templateParam("{\"code\":\"" + code + "\"}")
                .build();

        AsyncClient client = AsyncClient.builder()
                .region("cn-hangzhou") // Region ID
                .credentialsProvider(provider)
                .overrideConfiguration(
                        ClientOverrideConfiguration.create()
                                .setEndpointOverride("dysmsapi.aliyuncs.com")
                )
                .build();

        // Asynchronously get the return value of the API request
        CompletableFuture<SendSmsResponse> response = client.sendSms(sendSmsRequest);
        // Synchronously get the return value of the API request
        SendSmsResponse resp = response.get();
        // Close the client
        client.close();

        boolean res = resp.getBody().getCode().equals("OK");

        // 将发送失败消息发送到控制台
        if (!res) {
            Message.error("短信发送失败，请检查相关配置！", resp.getBody().getMessage());
        }

        return res;
    }
}
