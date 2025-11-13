package com.jemmy.shop.slideshow;

import com.jemmy.framework.annotation.FieldAttr;
import com.jemmy.framework.component.resources.ResourceAttr;
import com.jemmy.framework.component.resources.image.ResourceImage;
import com.jemmy.framework.controller.EntityKey;
import lombok.Getter;
import lombok.Setter;

import jakarta.persistence.Entity;
import jakarta.persistence.OneToOne;

@Getter
@Setter
public class SlideshowItem {

    @FieldAttr(value = "图片", required = true)
    @ResourceAttr
    private ResourceImage image;

    @FieldAttr("跳转链接")
    private String url;

}
