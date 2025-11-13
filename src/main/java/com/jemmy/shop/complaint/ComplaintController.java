package com.jemmy.shop.complaint;

import com.jemmy.framework.auto.admin.Admin;
import com.jemmy.framework.auto.admin.AutoAdmin;
import com.jemmy.framework.auto.admin.AutoMenu;
import com.jemmy.framework.auto.api.annotation.AutoAPI;
import com.jemmy.framework.auto.api.annotation.Post;
import com.jemmy.framework.auto.param.AutoParam;
import com.jemmy.framework.component.user.UserUtils;
import com.jemmy.framework.controller.JpaController;
import com.jemmy.framework.utils.result.Result;

@AutoAPI
public class ComplaintController extends JpaController<Complaint, ComplaintRepository> {

    @AutoAdmin(pages = AutoAdmin.Page.Table)
    @AutoMenu(title = "投诉", directory = {"店铺管理"})
    public static class _ADMIN extends Admin<Complaint, ComplaintController> {}

    @Post(title = "保存")
    public Result<String> save(@AutoParam Complaint complaint) {
        complaint.setUser(UserUtils.getUser());
        return super.controller.save(complaint);
    }

}
