package com.jemmy.framework.component.rich_text;

import com.jemmy.framework.auto.admin.Admin;
import com.jemmy.framework.auto.admin.AutoAdmin;
import com.jemmy.framework.auto.admin.AutoMenu;
import com.jemmy.framework.auto.api.annotation.AutoAPI;
import com.jemmy.framework.auto.api.annotation.Get;
import com.jemmy.framework.auto.page.enums.MenuIcon;
import com.jemmy.framework.auto.param.AutoParam;
import com.jemmy.framework.controller.JpaController;
import com.jemmy.framework.utils.result.Result;

@AutoAPI
public class RichTextController extends JpaController<RichText, RichTextRepository> {

    @AutoAdmin
    @AutoMenu(title = "富文本", icon = MenuIcon.RICH_TEXT, directory = "内容管理")
    public static class _Page extends Admin<RichText, RichTextController> {}

    @Get
    public Result<RichText> findByIdentifier(@AutoParam String i) {
        return super.controller.examineFind(repository.findByIdentifier(i));
    }
}
