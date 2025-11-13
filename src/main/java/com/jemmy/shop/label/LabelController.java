package com.jemmy.shop.label;

import com.jemmy.framework.auto.admin.Admin;
import com.jemmy.framework.auto.admin.AutoAdmin;
import com.jemmy.framework.auto.admin.AutoMenu;
import com.jemmy.framework.auto.api.annotation.AutoAPI;
import com.jemmy.framework.auto.api.annotation.Get;
import com.jemmy.framework.controller.JpaController;
import com.jemmy.framework.utils.result.Result;

import java.util.List;

@AutoAPI
public class LabelController extends JpaController<Label, LabelRepository> {

    @AutoAdmin
    @AutoMenu(title = "标签", directory = {"商城管理", "商品管理"})
    public static class _ADMIN extends Admin<Label, LabelController> {}

    @Get
    public Result<List<Label>> findAll() {
        return Result.HTTP200(repository.findAllToSort());
    }

}
