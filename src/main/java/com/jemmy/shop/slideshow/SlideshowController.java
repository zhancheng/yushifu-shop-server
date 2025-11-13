package com.jemmy.shop.slideshow;

import com.jemmy.framework.auto.admin.Admin;
import com.jemmy.framework.auto.admin.AutoAdmin;
import com.jemmy.framework.auto.admin.AutoMenu;
import com.jemmy.framework.auto.api.annotation.AutoAPI;
import com.jemmy.framework.auto.api.annotation.Get;
import com.jemmy.framework.auto.param.AutoParam;
import com.jemmy.framework.controller.JpaController;
import com.jemmy.framework.utils.result.Result;

import java.util.List;

@AutoAPI
public class SlideshowController extends JpaController<Slideshow, SlideshowRepository> {

    @AutoAdmin
    @AutoMenu(title = "轮播图", directory = "布局管理")
    public static class _ADMIN extends Admin<Slideshow, SlideshowController> {}

    @Get(title = "根据位置获取轮播图")
    public Result<Slideshow> findByType(@AutoParam SlideshowType type) {
        return Result.HTTP200(repository.findByType(type));
    }

    @Get(title = "根据位置获取轮播图（多项）")
    public Result<List<Slideshow>> findByTypes(@AutoParam List<SlideshowType> types) {
        return Result.HTTP200(repository.findByTypeIn(types));
    }
}
