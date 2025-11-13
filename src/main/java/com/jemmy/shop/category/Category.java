package com.jemmy.shop.category;

import com.jemmy.framework.annotation.EntityAttr;
import com.jemmy.framework.annotation.FieldAttr;
import com.jemmy.framework.auto.page.annotation.field.CreateAttr;
import com.jemmy.framework.auto.page.annotation.field.TableAttr;
import com.jemmy.framework.auto.page.annotation.field.Title;
import com.jemmy.framework.auto.page.type.select.SelectField;
import com.jemmy.framework.component.resources.ResourceAttr;
import com.jemmy.framework.component.resources.image.ResourceImage;
import com.jemmy.framework.controller.EntityKey;
import lombok.Getter;
import lombok.Setter;

import jakarta.persistence.*;
import java.util.List;

@Getter
@Setter
@Entity
@EntityAttr("商品分类")
@Inheritance(strategy= InheritanceType.TABLE_PER_CLASS)
public class Category extends EntityKey {

    @Title
    @FieldAttr(value = "名称", required = true)
    private String title;

    @FieldAttr(value = "图标", required = true)
    @ResourceAttr
    @OneToOne
    private ResourceImage icon;

    @FieldAttr(value = "排序")
    private int sort;

    @FieldAttr(value = "父级分类")
    @ManyToMany
    @SelectField
    private List<Category> parents;

    @FieldAttr(value = "首页显示（最多10项）", filter = true)
    private boolean displayHome;

    @Transient
    @TableAttr(disable = true)
    @CreateAttr(disable = true)
    private List<Category> children;
}
