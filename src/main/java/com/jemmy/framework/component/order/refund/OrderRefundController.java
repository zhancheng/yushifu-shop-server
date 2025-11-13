package com.jemmy.framework.component.order.refund;

import com.jemmy.framework.auto.admin.Admin;
import com.jemmy.framework.auto.admin.AutoAdmin;
import com.jemmy.framework.auto.admin.AutoMenu;
import com.jemmy.framework.auto.api.annotation.AutoAPI;
import com.jemmy.framework.controller.JpaController;
import com.jemmy.framework.utils.result.Result;

@AutoAPI
public class OrderRefundController extends JpaController<OrderRefund, OrderRefundRepository> {

    @AutoAdmin(pages = AutoAdmin.Page.Table)
    @AutoMenu(title = "退款申请", directory = "订单管理")
    public static class _Page extends Admin<OrderRefund, OrderRefundController> {}

    public Result<String> apply(OrderRefund refund) {
        // 待审核状态
        refund.setRefundStatus(RefundStatus.REVIEW);
        // 保存
        return controller.save(refund);
    }

}
