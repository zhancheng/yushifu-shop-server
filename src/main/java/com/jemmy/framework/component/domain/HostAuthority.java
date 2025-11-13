package com.jemmy.framework.component.domain;

import com.jemmy.framework.utils.value.StringListValue;

import java.util.ArrayList;
import java.util.List;

public class HostAuthority extends StringListValue {

    public enum HostAuthorityEnum {

        NONE("无限制"),
        CODE_LOGIN("二维码登录");

        private final String name;

        HostAuthorityEnum(String name) {
            this.name = name;
        }

        public String getName() {
            return name;
        }

        public static String[] getSelectValues() {
            List<String> strings = new ArrayList<>();

            for (HostAuthorityEnum e : HostAuthorityEnum.values()) {
                strings.add(e.name() + ":" + e.name);
            }

            return strings.toArray(new String[]{});
        }
    }

    public HostAuthority() {
        super(HostAuthorityEnum.getSelectValues());
    }

}
