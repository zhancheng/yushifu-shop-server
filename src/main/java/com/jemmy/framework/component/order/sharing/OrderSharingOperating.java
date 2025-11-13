package com.jemmy.framework.component.order.sharing;

import com.jemmy.framework.auto.page.operating.Operating;
import com.jemmy.framework.auto.page.operating.OperatingType;
import org.springframework.web.bind.annotation.RequestMethod;

public class OrderSharingOperating {

    Operating profitSharing = new Operating(OperatingType.REQUEST, "分账", "*{api}/ProfitSharing?uuid=&{uuid}", "&{sharingStatus} == '冻结'", RequestMethod.POST);

}
