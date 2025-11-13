package com.jemmy.framework.admin.exception;

import com.jemmy.framework.auto.page.operating.Operating;
import com.jemmy.framework.auto.page.operating.OperatingType;
import com.jemmy.framework.auto.page.operating.TableOperating;

public class ExceptionTableOperating implements TableOperating {

    Operating detail = new Operating(OperatingType.ENTITY, "详情");

}
