package com.jemmy.framework.component.language;

import com.jemmy.framework.annotation.EntityAttr;
import com.jemmy.framework.annotation.FieldAttr;
import com.jemmy.framework.auto.page.annotation.StepAttr;
import com.jemmy.framework.auto.page.annotation.field.EditorField;
import com.jemmy.framework.auto.page.annotation.field.TableAttr;
import com.jemmy.framework.auto.page.annotation.field.Title;
import com.jemmy.framework.auto.page.type.select.SelectField;
import com.jemmy.framework.controller.EntityKey;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
@EntityAttr("语言包")
public class Language extends EntityKey {

    @Title
    @StepAttr(name = "info", title = "信息")
    @FieldAttr(value = "名称", required = true, search = true, unique = true)
    private String name;

    @FieldAttr("对齐方式")
    @StepAttr(mappedBy = "info")
    @SelectField(fixed = {"left:左", "right:右"})
    private String align = "left";

    @FieldAttr("是否默认")
    @StepAttr(mappedBy = "info")
    private boolean isDefault = false;

    @FieldAttr(value = "语言包", required = true)
    @EditorField
    @StepAttr(name = "data", title = "语言包数据")
    @Column(columnDefinition = "text")
    @TableAttr(disable = true)
    private String data;

    public Language() {
    }

    public Language(String name, String data) {
        this.name = name;
        this.data = data;
    }

}
