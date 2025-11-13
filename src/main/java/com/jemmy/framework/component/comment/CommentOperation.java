package com.jemmy.framework.component.comment;

import com.jemmy.framework.auto.page.operating.Operating;
import com.jemmy.framework.auto.page.operating.OperatingType;
import com.jemmy.framework.auto.page.operating.TableOperating;

public class CommentOperation implements TableOperating {

    Operating allow = new Operating(OperatingType.REQUEST, "审核通过", "*{api}/CheckByUuid?uuid=&{uuid}", "&{checkStatus} != '审核通过'");

    Operating refuse = new Operating(OperatingType.REQUEST, "拒绝", "*{api}/CheckByUuid?uuid=&{uuid}", "&{checkStatus} == '未审核'");
}
