package com.jemmy.shop.category;

import com.jemmy.framework.auto.admin.Admin;
import com.jemmy.framework.auto.admin.AutoAdmin;
import com.jemmy.framework.auto.admin.AutoMenu;
import com.jemmy.framework.auto.api.annotation.AutoAPI;
import com.jemmy.framework.auto.api.annotation.Get;
import com.jemmy.framework.auto.param.AutoParam;
import com.jemmy.framework.controller.JpaController;
import com.jemmy.framework.utils.result.Result;
import org.springframework.data.domain.Sort;

import java.util.List;

@AutoAPI
public class CategoryController extends JpaController<Category, CategoryRepository> {

    private final CategoryMapper mapper;

    public CategoryController(CategoryMapper mapper) {
        this.mapper = mapper;
    }

    @AutoAdmin
    @AutoMenu(title = "分类", directory = {"商城管理", "商品管理"})
    public static class _ADMIN extends Admin<Category, CategoryController> {}

    @Get(title = "获取所有分类")
    public Result<List<Category>> findAll() {
        return Result.HTTP200(mapper.findAll());
    }

    @Get(title = "获取所有首级商品分类")
    public Result<List<Category>> findAllDisplayHome() {
        return Result.HTTP200(mapper.findAllDisplayHome());
    }
}
