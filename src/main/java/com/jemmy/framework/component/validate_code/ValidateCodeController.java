package com.jemmy.framework.component.validate_code;

import com.jemmy.framework.admin.controller.TokenController;
import com.jemmy.framework.auto.api.annotation.AutoAPI;
import com.jemmy.framework.auto.api.annotation.Get;
import com.jemmy.framework.auto.param.AutoParam;
import com.jemmy.framework.component.ali.sms.AliSmsController;
import com.jemmy.framework.data.redis.Redis;
import com.jemmy.framework.exception.ResultException;
import com.jemmy.framework.utils.ClassUtils;
import com.jemmy.framework.utils.Verify;
import com.jemmy.framework.utils.result.Result;
import org.springframework.scheduling.annotation.Scheduled;

import java.util.Date;
import java.util.Random;
import java.util.Set;

@AutoAPI("ValidateCode")
public class ValidateCodeController {
    private final Redis<ValidateCode> redisHash;

    private final Redis<String> frequency = new Redis<>("validate_code_frequency");

    private final TokenController tokenController;

    public ValidateCodeController(TokenController tokenController) {
        this.tokenController = tokenController;
        redisHash = new Redis<>("validateCode");
    }

    @Get
    public Result<ValidateCode> getCode(@AutoParam String nature, @AutoParam(required = false) String check, @AutoParam(required = false, defaults = "STRING") ValidateCodeType type) {
        return Result.HTTP200(this.getImage(nature, check, type));
    }

    public String sendPhoneCode(String phone, String nature) throws Exception {
        // 60 秒内不能重复发送
        if (frequency.get(phone) != null) {
            throw new ResultException(Result.HTTP400("操作频繁，请于一分钟后再试！", "FREQUENCY"));
        }

        // 设置 60 秒超时
        frequency.put(phone, null, 60000L);

        Random random = new Random();
        String c = String.valueOf(random.nextInt(900000) + 100000);

        // 发送短信验证码
        if (!AliSmsController.send(phone, c)) {
            throw new ResultException(Result.HTTP400("验证码发送失败！", "SEND_ERROR"));
        }

        ValidateCode validateCode = new ValidateCode();

        validateCode.setNature(nature);
        validateCode.setCode(c);
        validateCode.setCheck(phone);
        // 有效期 5 分钟
        validateCode.setAging(5 * 60 * 1000L);

        redisHash.put(validateCode.getId(), validateCode);

        return validateCode.getId();
    }

    public ValidateCode get(String nature, ValidateCodeType type) {
        // 默认时效为 10 分钟
        return this.get(nature, 10 * 60 * 1000L, type);
    }

    public ValidateCode get(String nature, Long aging, ValidateCodeType type) {
        ValidateCode code = ValidateCodeUtil.getCode(nature, aging, type);
        // 写入 redis 缓存
        redisHash.put(code.getId(), code);
        // 返回实体
        return code;
    }

    public ValidateCode get(String nature, Long aging, String check, ValidateCodeType type) {
        ValidateCode code = ValidateCodeUtil.getCode(nature, aging, type);
        code.setCheck(check);
        // 写入 redis 缓存
        redisHash.put(code.getId(), code);
        // 返回实体
        return code;
    }

    public ValidateCode getImage(String nature, String check, ValidateCodeType type) {
        // 默认时效为 10 分钟
        return this.getImage(nature, 10 * 60 * 1000L, check, type);
    }

    public ValidateCode getImage(String nature, Long aging, String check, ValidateCodeType type) {
        ValidateCode code = ValidateCodeUtil.getImageCode(nature, aging, check, type);
        // 写入 redis 缓存
        redisHash.put(code.getId(), code);
        // 返回实体
        return code;
    }

    public Verify verify(String nature, String id, String code) {
        return this.verify(nature, id, code, null);
    }

    public Verify verify(String nature, String id, String code, String check) {
        // 判断 ID 是否存在
        if (!redisHash.exists(id)) {
            return Verify.invalid("Data does not exist", "DATA_NOT_EXIST");
        }

        ValidateCode validateCode = redisHash.get(id);

        // 判断类型是否一致
        if (!validateCode.getNature().equals(nature)) {
            return Verify.invalid("Data type does not match", "DATA_TYPE_NOT_MATCH");
        }

        // 验证码错误
        if (!validateCode.getCode().equals(code)) {
            return Verify.invalid("Verification code error", "CODE_ERROR");
        }

        // 超时
        if (validateCode.getCreateDate().getTime() + validateCode.getAging() < new Date().getTime()) {
            // 返回超时
            return Verify.invalid("Verification code has expired", "CODE_EXPIRED");
        }

        // 校验失败
        if (ClassUtils.isExist(check) && !validateCode.getCheck().equals(check)) {
            return Verify.invalid("check failed", "CHECK_FAILED");
        }

        // 验证完毕则删除验证码实体
        redisHash.delete(id);

        return Verify.valid();
    }

    /**
     * 定时清理任务：每天凌晨 3 点
     */
    @Scheduled(cron = "0 0 3 * * ?")
    private void regularCleanup() {
        Set<String> set = redisHash.keys();

        for (String s : set) {
            ValidateCode code = redisHash.get(s);

            // 判断超时
            if (code.getCreateDate().getTime() + code.getAging() < new Date().getTime()) {
                // 过期删除验证码实体
                redisHash.delete(s);
            }
        }
    }
}
