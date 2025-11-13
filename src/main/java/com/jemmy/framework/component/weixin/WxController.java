package com.jemmy.framework.component.weixin;

import com.github.wxpay.sdk.WXPayUtil;
import com.jemmy.config.WxConfig;
import com.jemmy.framework.auto.api.annotation.Api;
import com.jemmy.framework.auto.api.annotation.AutoAPI;
import com.jemmy.framework.auto.api.annotation.Get;
import com.jemmy.framework.auto.api.annotation.Post;
import com.jemmy.framework.auto.param.AutoParam;
import com.jemmy.framework.auto.param.AutoParamType;
import com.jemmy.framework.component.json.JemmyJson;
import com.jemmy.framework.component.weixin.access_token.AccessTokenInt;
import com.jemmy.framework.component.weixin.entity.Ticket;
import com.jemmy.framework.component.weixin.entity.WeMessageParam;
import com.jemmy.framework.component.weixin.wxpay.utils.SortUtils;
import com.jemmy.framework.utils.request.Request;
import com.jemmy.framework.utils.request.RequestResult;
import com.jemmy.framework.utils.request.Uri;
import com.jemmy.framework.utils.result.Result;
import org.apache.commons.codec.digest.DigestUtils;
import org.apache.commons.lang.RandomStringUtils;
import org.springframework.web.bind.annotation.RequestMethod;

import javax.crypto.BadPaddingException;
import javax.crypto.Cipher;
import javax.crypto.IllegalBlockSizeException;
import javax.crypto.NoSuchPaddingException;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.net.http.HttpRequest;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.InvalidAlgorithmParameterException;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.util.*;

@AutoAPI("WeiXin")
public class WxController {
    private static final Request request = new Request();

    @Api(method = { RequestMethod.GET, RequestMethod.POST })
    public Object notify(@AutoParam(type = AutoParamType.JSON) JemmyJson param) throws Exception {
        // 将 token、timestamp、nonce、encrypt 放入数组并排序
        String[] arr = new String[]{ param.getString("nonce"), param.getString("timestamp"), WxConfig.pushToken };
        Arrays.sort(arr);

        // 拼接排序后的字符串
        StringBuilder sb = new StringBuilder();
        for (String s : arr) {
            sb.append(s);
        }

        // 计算 SHA1 值
        String calculatedSignature = DigestUtils.sha1Hex(sb.toString());

        if (!calculatedSignature.equals(param.getString("signature"))) {
            throw new RuntimeException("微信消息推送签名校验失败");
        }

        if (param.containsKey("echostr")) {
            return param.getString("echostr");
        }

        // 处理加密消息
        if (param.getString("encrypt_type").equals("aes")) {
            String strData = decrypt(param.getString("Encrypt"));
            JemmyJson json = JemmyJson.toJemmyJson(strData);
            WxNotify.emit(json.getString("Event"), json);
        }

        return "success";
    }

    @Get
    public Result<JemmyJson> getSessionKey(@AutoParam String code, @AutoParam(required = false, defaults = "we", matching = {"we", "mp"}) String platform) {

        Uri uri;

        if (platform.equals("we")) {
            uri = Uri.of(WxUrl.code2Session).setParam("appid", WxConfig.weAppId).setParam("secret", WxConfig.weAppSecret).setParam("js_code", code).setParam("grant_type", "authorization_code");
        } else {
            uri = Uri.of(WxUrl.code2Session).setParam("appid", WxConfig.mpAppId).setParam("secret", WxConfig.mpSecret).setParam("js_code", code).setParam("grant_type", "authorization_code");
        }

        var httpRequest = HttpRequest.newBuilder()
                .uri(uri.build())
                .GET()
                .build();

        return request.send(httpRequest).toJsonStatus();
    }

    @Post("PhoneNumberDecrypt")
    public Result<JemmyJson> decrypt(@AutoParam String encryptedData, @AutoParam String iv, @AutoParam String key) throws NoSuchPaddingException, NoSuchAlgorithmException, InvalidAlgorithmParameterException, InvalidKeyException, BadPaddingException, IllegalBlockSizeException {
        Base64.Decoder decoder = Base64.getDecoder();

        byte[] sessionKeyBytes = decoder.decode(key);
        byte[] ivBytes = decoder.decode(iv);
        byte[] encryptedBytes = decoder.decode(encryptedData);

        // JDK does not support PKCS7Padding, use PKCS5Padding instead
        Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
        SecretKeySpec skeySpec = new SecretKeySpec(sessionKeyBytes, "AES");
        IvParameterSpec ivSpec = new IvParameterSpec(ivBytes);
        cipher.init(Cipher.DECRYPT_MODE, skeySpec, ivSpec);
        byte[] ret = cipher.doFinal(encryptedBytes);

        return Result.HTTP200(JemmyJson.toJemmyJson(ret));
    }

    @Get
    public Result<JemmyJson> getJsConfig() throws Exception {
        Map<String, String> p = new HashMap<>();

        p.put("noncestr", RandomStringUtils.randomAlphanumeric(32));
        p.put("jsapi_ticket", Ticket.get("MP"));
        p.put("timestamp", String.valueOf(new Date().getTime()));
        p.put("url", "http://test.shltds.com");

        StringBuilder sortedParameters = SortUtils.mapByAscii(p);
        String sign = WXPayUtil.MD5(sortedParameters.toString());

        JemmyJson res = new JemmyJson();

        res.put("appId", WxConfig.mpAppId);
        res.put("timestamp", p.get("timestamp"));
        res.put("nonceStr", p.get("noncestr"));
        res.put("signature", sign);

        return Result.HTTP200(res);
    }

    /**
     * 发送小程序订阅消息
     */
    public static Boolean sendWeMessage(WeMessageParam weMessageParam) {
        Uri uri = Uri.of(WxUrl.weMessage).setParam("access_token", AccessTokenInt.WE.get());

        var httpRequest = HttpRequest.newBuilder()
                .uri(uri.build())
                .POST(HttpRequest.BodyPublishers.ofString(JemmyJson.toJSONString(weMessageParam)))
                .build();

        RequestResult result = request.send(httpRequest);

        System.out.println(result.toJson());

        return result.isNormal();
    }

    // 完整解密流程
    // 微信解密方法，假设PKCS7Encoder.decode实现了去除补位
    public static String decrypt(String encrypt) throws Exception {
        // 将encodingAESKey补全为标准Base64字符串
        byte[] aesKey = org.apache.commons.codec.binary.Base64.decodeBase64(WxConfig.encodingAESKey + "=");
        Cipher cipher = Cipher.getInstance("AES/CBC/NoPadding");
        SecretKeySpec keySpec = new SecretKeySpec(aesKey, "AES");
        // IV取aesKey的前16字节
        IvParameterSpec iv = new IvParameterSpec(Arrays.copyOfRange(aesKey, 0, 16));
        cipher.init(Cipher.DECRYPT_MODE, keySpec, iv);

        // 对密文进行Base64解码，然后解密
        byte[] encrypted = org.apache.commons.codec.binary.Base64.decodeBase64(encrypt);
        byte[] original = cipher.doFinal(encrypted);

        // 去除PKCS7填充
        byte[] bytes = PKCS7Encoder.decode(original);

        // 解密格式：16字节随机字符串 + 4字节网络字节序消息长度 + 消息正文 + appId
        int msgLength = recoverNetworkBytesOrder(Arrays.copyOfRange(bytes, 16, 20));
        String content = new String(Arrays.copyOfRange(bytes, 20, 20 + msgLength), StandardCharsets.UTF_8);
        String fromAppId = new String(Arrays.copyOfRange(bytes, 20 + msgLength, bytes.length), StandardCharsets.UTF_8);

        if (!fromAppId.equals(WxConfig.weAppId)) {
            throw new RuntimeException("AppId不匹配");
        }

        return content;
    }

    // 将4字节转换为整数（网络字节序）
    private static int recoverNetworkBytesOrder(byte[] orderBytes) {
        ByteBuffer buffer = ByteBuffer.wrap(orderBytes);
        return buffer.getInt();
    }

    /**
     * 基于PKCS7的填充算法.
     */
    private static class PKCS7Encoder {
        private static final int BLOCK_SIZE = 32;

        private static byte[] encode(byte[] src) {
            int count = src.length;
            // 计算需要填充的位数
            int amountToPad = BLOCK_SIZE - (count % BLOCK_SIZE);
            // 获得补位所用的字符
            byte pad = (byte) (amountToPad & 0xFF);
            byte[] pads = new byte[amountToPad];
            for (int index = 0; index < amountToPad; index++) {
                pads[index] = pad;
            }
            int length = count + amountToPad;
            byte[] dest = new byte[length];
            System.arraycopy(src, 0, dest, 0, count);
            System.arraycopy(pads, 0, dest, count, amountToPad);
            return dest;
        }

        private static byte[] decode(byte[] decrypted) {
            int pad = decrypted[decrypted.length - 1];
            if (pad < 1 || pad > BLOCK_SIZE) {
                pad = 0;
            }
            if (pad > 0) {
                return Arrays.copyOfRange(decrypted, 0, decrypted.length - pad);
            }
            return decrypted;
        }
    }
}
