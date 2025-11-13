package com.jemmy.framework.component.order.expense;

import com.jemmy.framework.annotation.EntityAttr;
import com.jemmy.framework.auto.admin.Admin;
import com.jemmy.framework.auto.admin.AutoAdmin;
import com.jemmy.framework.auto.admin.AutoMenu;
import com.jemmy.framework.auto.api.annotation.AutoAPI;
import com.jemmy.framework.component.order.Order;
import com.jemmy.framework.controller.JpaController;
import com.jemmy.framework.utils.ClassUtils;

@AutoAPI
public class ExpenseRecordController extends JpaController<ExpenseRecord, ExpenseRecordRepository> {

    @AutoAdmin(pages = AutoAdmin.Page.Table)
    @AutoMenu(title = "消费记录", hidden = true)
    public static class _Page extends Admin<ExpenseRecord, ExpenseRecordController> {}

    /**
     * 保存记录
     */
    public void saveRecord(Order order) {
        ExpenseRecord record = new ExpenseRecord();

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

        record.setName(order.getName());
        record.setPrice(order.getPrice());
        record.setOrderEntity(order.getClass().getName());
        record.setUserId(order.getUser().getUuid());
        record.setOrderNumber(order.getOrderNumber());
        record.setOrderId(order.getUuid());

        controller.onlySave(record);
    }

}
