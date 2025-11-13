package com.jemmy.shop.slideshow;

import com.jemmy.framework.annotation.EntityAttr;
import com.jemmy.framework.annotation.FieldAttr;
import com.jemmy.framework.auto.page.annotation.field.TableAttr;
import com.jemmy.framework.auto.page.type.select.SelectField;
import com.jemmy.framework.controller.EntityKey;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Setter
@Getter
@Entity
@EntityAttr("轮播图")
public class Slideshow extends EntityKey {

    @FieldAttr(value = "位置", required = true, unique = true, newest = true)
    @SelectField
    private SlideshowType type;

    @FieldAttr(value = "是否启用", required = true)
    private boolean enable;

    @TableAttr(disable = true)
    @Column(columnDefinition = "text")
    @Convert(converter = ConverterSlideshowItem.class)
    @FieldAttr(value = "图片配置", required = true)
    private List<SlideshowItem> items;

}
