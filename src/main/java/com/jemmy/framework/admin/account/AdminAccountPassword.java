package com.jemmy.framework.admin.account;

import com.jemmy.framework.annotation.FieldAttr;
import com.jemmy.framework.component.password.Password;
import lombok.Data;

@Data
public class AdminAccountPassword {

    @FieldAttr(value = "密码", required = true)
    private Password password;

}
