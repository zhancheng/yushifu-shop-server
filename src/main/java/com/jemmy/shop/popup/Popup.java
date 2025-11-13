package com.jemmy.shop.popup;

import com.jemmy.framework.annotation.EntityAttr;
import com.jemmy.framework.annotation.FieldAttr;
import com.jemmy.framework.auto.page.annotation.field.CreateAttr;
import com.jemmy.framework.auto.page.annotation.field.TableAttr;
import com.jemmy.framework.auto.page.type.select.SelectField;
import com.jemmy.framework.component.resources.ResourceAttr;
import com.jemmy.framework.component.resources.image.ResourceImage;
import com.jemmy.framework.controller.EntityKey;
import lombok.Getter;
import lombok.Setter;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.OneToMany;
import java.util.Date;
import java.util.List;

@Getter
@Setter
@Entity
@EntityAttr("弹窗")
public class Popup extends EntityKey {

    @TableAttr(disable = true)
    @CreateAttr(disable = true, edit = false)
    @Column(name = "id", columnDefinition = "bigint(20) not null UNIQUE key auto_increment")
    private Long id;

    @OneToMany
    @ResourceAttr
    @FieldAttr(value = "图片", required = true)
    private List<ResourceImage> images;

    @FieldAttr(value = "模式", required = true)
    @SelectField(fixed = { "ONLY:仅显示一次", "ALWAYS:始终显示" })
    private String pattern;

    @FieldAttr(value = "启用", required = true)
    private boolean enable;

    @TableAttr(width = 250)
    @FieldAttr("开始时间")
    private Date startDate;

    @TableAttr(width = 250)
    @FieldAttr("结束时间")
    private Date endDate;

    @FieldAttr("跳转链接")
    private String link;

}
