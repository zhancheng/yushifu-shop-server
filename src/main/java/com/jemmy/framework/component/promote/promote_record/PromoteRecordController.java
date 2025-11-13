package com.jemmy.framework.component.promote.promote_record;

import com.jemmy.framework.annotation.EntityAttr;
import com.jemmy.framework.auto.admin.Admin;
import com.jemmy.framework.auto.admin.AutoAdmin;
import com.jemmy.framework.auto.admin.AutoMenu;
import com.jemmy.framework.auto.api.annotation.AutoAPI;
import com.jemmy.framework.component.order.Order;
import com.jemmy.framework.component.promote.Promote;
import com.jemmy.framework.controller.ControllerAttr;
import com.jemmy.framework.controller.JpaController;
import com.jemmy.framework.user.User;
import com.jemmy.framework.utils.ClassUtils;
import com.jemmy.framework.utils.result.Result;

@AutoAPI
@ControllerAttr
public class PromoteRecordController extends JpaController<PromoteRecord, PromoteRecordRepository> {

    @AutoAdmin(pages = AutoAdmin.Page.Table)
    @AutoMenu(title = "推广记录", directory = "推广管理", authority = "Promote")
    public static class _API extends Admin<PromoteRecord, PromoteRecordController> {}

    public Result<String> saveByOrderAndPromote(Order<User> order, Promote promote, Double commission) {
        PromoteRecord record = new PromoteRecord();

        Class<?> clazz = order.getClass();

        if (clazz.isAnnotationPresent(EntityAttr.class)) {
            EntityAttr attr = order.getClass().getAnnotation(EntityAttr.class);
            // 拿实体属性中的标题值
            record.setTitle(attr.value());
        }

        // 标题没有值，赋予默认值
        if (ClassUtils.isBlank(record.getTitle())) {
            record.setTitle("订单");
        }

        record.setOrderEntity(order.getClass().getName());
        record.setClient(order.getUser());
        record.setPromoteUser(order.getPromoteUser());
        record.setPromote(promote);
        record.setCommission(commission);
        record.setTransaction(Double.valueOf(order.getPrice()));
        record.setOrderNumber(order.getUuid());

        return controller.save(record);
    }
}
