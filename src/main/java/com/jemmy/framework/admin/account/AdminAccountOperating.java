package com.jemmy.framework.admin.account;

import com.jemmy.framework.auto.page.AdminPage;
import com.jemmy.framework.auto.page.operating.Operating;
import com.jemmy.framework.auto.page.operating.OperatingType;
import com.jemmy.framework.auto.page.operating.TableOperating;
import org.springframework.web.bind.annotation.RequestMethod;

public class AdminAccountOperating implements TableOperating {

    Operating changePassword = new Operating(OperatingType.FORM, "修改密码", "*{api}/ChangePassword?uuid=&{uuid}")
            .setMethod(RequestMethod.POST)
            .setBackground("#38a373")
            .setForms(AdminPage.getFormStructure(AdminAccountPassword.class));

}
