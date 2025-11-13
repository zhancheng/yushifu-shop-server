package com.jemmy.shop.goods;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.jemmy.framework.annotation.EntityAttr;
import com.jemmy.framework.annotation.FieldAttr;
import com.jemmy.framework.auto.api.annotation.WebFilter;
import com.jemmy.framework.auto.page.annotation.field.CreateAttr;
import com.jemmy.framework.auto.page.annotation.field.TableAttr;
import com.jemmy.framework.auto.page.annotation.field.Title;
import com.jemmy.framework.auto.page.type.FieldType;
import com.jemmy.framework.auto.page.type.select.SelectField;
import com.jemmy.framework.component.resources.ResourceAttr;
import com.jemmy.framework.component.resources.image.ResourceImage;
import com.jemmy.framework.controller.EntityKey;
import com.jemmy.shop.category.Category;
import com.jemmy.shop.label.Label;
import com.jemmy.shop.specification.GoodsSpecification;
import lombok.Getter;
import lombok.Setter;

import jakarta.persistence.*;
import org.hibernate.annotations.Formula;

import java.util.List;

@Getter
@Setter
@Entity
@EntityAttr("商品")
@Inheritance(strategy= InheritanceType.TABLE_PER_CLASS)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class Goods extends EntityKey {

    @TableAttr(disable = true)
    @CreateAttr(disable = true, edit = false)
    @Column(name = "id", columnDefinition = "bigint(20) not null UNIQUE key auto_increment")
    private Long id;

    @FieldAttr(value = "商品类型")
    @SelectField(fixed = {"1:实物商品", "2:虚拟商品"})
    private String type;

    @Title
    @FieldAttr(value = "名称", required = true)
    private String title;

    @FieldAttr(value = "价格", required = true, type = FieldType.Price)
    private Integer price;

    @FieldAttr(value = "库存数量（无规格时必填）")
    @CreateAttr(where = "&{specifications} == null || &{specifications}.length == 0")
    private long stock = 0L;

    @FieldAttr("商品状态")
    @SelectField(fixed = {"1:正常销售", "2:已下架", "3:缺货"})
    private Integer state = 1;

    @ManyToOne
    @FieldAttr("分类")
    @SelectField
    private Category category;

    @FieldAttr("销量")
    @CreateAttr(disable = true)
    private int sales;

    @FieldAttr("好评率")
    @CreateAttr(disable = true)
    @Formula("(select coalesce(avg(c.score), 0) from comment c where c.identifier = uuid and c.source = 'GOODS')")
    private double favorable;

    @OneToOne
    @ResourceAttr
    @FieldAttr(value = "封面图", required = true)
    private ResourceImage cover;

    @OneToMany
    @ResourceAttr
    @FieldAttr(value = "轮播图", required = true)
    private List<ResourceImage> carousel;

    @FieldAttr("价格单位")
    private String unit;

    @OneToMany
    @TableAttr(disable = true)
    @FieldAttr(value = "商品规格")
    private List<GoodsSpecification> specifications;

    @FieldAttr("兑换所需积分")
    private Long points;

    @ManyToMany
    @FieldAttr("标签")
    @SelectField
    private List<Label> labels;

    @Basic(fetch = FetchType.LAZY)
    @TableAttr(disable = true)
    @Column(columnDefinition = "text")
    @FieldAttr(value = "商品介绍", type = FieldType.Textarea)
    private String intro;

    @WebFilter(block = {"/Goods/FindByUuid"})
    @Column(columnDefinition = "text")
    @FieldAttr(value = "下载信息", type = FieldType.Textarea)
    @CreateAttr(where = "&{type} == '2'")
    private String downloadInfo;

    @Basic(fetch = FetchType.LAZY)
    @WebFilter(allows = {"/Goods/FindByUuid"})
    @TableAttr(disable = true)
    @Column(columnDefinition = "text")
    @FieldAttr(value = "商品详情", type = FieldType.RichText)
    private String details;

    @TableAttr(disable = true)
    @CreateAttr(disable = true)
    private Integer cart;

}
