package com.jemmy.shop.goods;

import com.jemmy.framework.auto.page.operating.Message;
import com.jemmy.framework.auto.page.operating.Operating;
import com.jemmy.framework.auto.page.operating.OperatingType;
import com.jemmy.framework.auto.page.operating.TableOperating;
import org.springframework.web.bind.annotation.RequestMethod;

public class GoodsTableOperating implements TableOperating {
    Operating outShelf = new Operating(OperatingType.REQUEST, RequestMethod.POST, "下架", "*{api}/OutShelf?goods=&{uuid}", new Message("是否确定下架所选商品？"), "&{state} == '正常销售'");

    Operating hitShelf = new Operating(OperatingType.REQUEST, RequestMethod.POST, "上架", "*{api}/HitShelf?goods=&{uuid}", new Message("是否确定上架所选商品？"), "&{state} == '已下架'");

}
