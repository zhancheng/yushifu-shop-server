package com.jemmy.framework.component.rich_text;

import com.jemmy.framework.annotation.EntityAttr;
import com.jemmy.framework.annotation.FieldAttr;
import com.jemmy.framework.auto.page.annotation.field.CreateAttr;
import com.jemmy.framework.auto.page.annotation.field.TableAttr;
import com.jemmy.framework.auto.page.type.FieldType;
import com.jemmy.framework.controller.EntityKey;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@EntityAttr("富文本")
public class RichText extends EntityKey {

    @FieldAttr(value = "标题", required = true)
    private String title;

    @FieldAttr(value = "标识符", required = true, unique = true, newest = true)
    private String identifier;

    @TableAttr(disable = true)
    @CreateAttr(type = FieldType.RichText)
    @Column(columnDefinition = "text")
    @FieldAttr(value = "文本内容")
    private String content;

}
