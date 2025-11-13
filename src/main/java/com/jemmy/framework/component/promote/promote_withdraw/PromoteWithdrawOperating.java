package com.jemmy.framework.component.promote.promote_withdraw;

import com.jemmy.framework.auto.page.operating.Operating;
import com.jemmy.framework.auto.page.operating.OperatingType;
import com.jemmy.framework.auto.page.operating.TableOperating;

public class PromoteWithdrawOperating implements TableOperating {

    Operating allow = new Operating(OperatingType.REQUEST, "通过", "*{api}/Audit?t=allow&i=&{uuid}");

    Operating refuse = new Operating(OperatingType.REQUEST, "拒绝", "*{api}/Audit?t=refuse&i=&{uuid}");
}
