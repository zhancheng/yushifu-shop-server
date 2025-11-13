package com.jemmy.framework.component.user.sign_in;

import com.jemmy.framework.matches.FieldMatchProcessor;
import com.jemmy.framework.utils.ClassUtils;

public class SignInBonusPointsMatchProcessor implements FieldMatchProcessor {

    @Override
    public boolean process(String fieldName, Object fieldValue) {
        if (ClassUtils.isBlank(fieldValue)) {
            return false;
        }

        if ("bonusPoints".equals(fieldName)) {
            String rule = ((String) fieldValue).replaceAll("\\s+", "");
            // 规则支持 2n、n+2、2 等形式
            return rule.matches("^\\d+n$")      // 形如 2n
                    || rule.matches("^n\\+\\d+$") // 形如 n+2
                    || rule.matches("^\\d+$");    // 形如 2
        }

        return true;
    }
}
