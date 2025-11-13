package com.jemmy.shop.popup;

import com.jemmy.framework.auto.admin.Admin;
import com.jemmy.framework.auto.admin.AutoAdmin;
import com.jemmy.framework.auto.admin.AutoMenu;
import com.jemmy.framework.auto.api.annotation.AutoAPI;
import com.jemmy.framework.auto.api.annotation.Get;
import com.jemmy.framework.auto.param.AutoParam;
import com.jemmy.framework.controller.JpaController;
import com.jemmy.framework.utils.result.Result;

@AutoAPI
public class PopupController extends JpaController<Popup, PopupRepository> {

    @AutoAdmin
    @AutoMenu(title = "弹窗", directory = { "布局管理" })
    public static class _ADMIN extends Admin<Popup, PopupController> {}

    @Get
    public Result<Popup> findNewestById(@AutoParam(required = false) Long id) {
        if (id == null) {
            return Result.HTTP200(repository.findNewest());
        }
        return Result.HTTP200(repository.findNewest(id));
    }

}
