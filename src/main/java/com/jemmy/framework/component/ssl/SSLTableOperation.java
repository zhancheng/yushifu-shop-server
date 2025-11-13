package com.jemmy.framework.component.ssl;

import com.jemmy.framework.auto.page.operating.Operating;
import com.jemmy.framework.auto.page.operating.OperatingType;
import com.jemmy.framework.auto.page.operating.TableOperating;

public class SSLTableOperation implements TableOperating {

    Operating upload = new Operating(OperatingType.FILE, "上传ZIP文件", "*{api}/Deploy?uuid=&{uuid}");

}
