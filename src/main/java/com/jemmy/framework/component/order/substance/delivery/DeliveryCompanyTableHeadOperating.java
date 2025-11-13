package com.jemmy.framework.component.order.substance.delivery;

import com.jemmy.framework.auto.page.operating.Operating;
import com.jemmy.framework.auto.page.operating.OperatingType;
import com.jemmy.framework.auto.page.operating.TableHeadOperating;
import org.springframework.web.bind.annotation.RequestMethod;

public class DeliveryCompanyTableHeadOperating extends TableHeadOperating {

    Operating data = new Operating(OperatingType.REQUEST, "通过微信导入", "*{api}/UpdateByWeiXin")
            .setMethod(RequestMethod.POST)
            .setBackground("#07C160");

}
