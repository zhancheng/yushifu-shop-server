package com.jemmy.framework.admin.exception;

import com.jemmy.framework.auto.admin.Admin;
import com.jemmy.framework.auto.admin.AutoAdmin;
import com.jemmy.framework.controller.ControllerAttr;
import com.jemmy.framework.controller.JpaController;
import com.jemmy.framework.utils.NumberUtils;

@ControllerAttr
public class ExceptionController extends JpaController<Exception, ExceptionRepository> {

    @AutoAdmin(pages = AutoAdmin.Page.Table, operating = ExceptionTableOperating.class)
    public static class _ADMIN extends Admin<Exception, ExceptionController> {}

    public Integer getTodayNumber() {
        return NumberUtils.defaults(repository.findTodayNumber(), 0);
    }

    public Integer getYesterdayNumber() {
        return NumberUtils.defaults(repository.findYesterdayNumber(), 0);
    }

}
