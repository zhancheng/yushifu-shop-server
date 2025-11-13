package com.jemmy.framework.component.collect;

import com.jemmy.framework.annotation.EntityAttr;
import com.jemmy.framework.annotation.FieldAttr;
import com.jemmy.framework.auto.page.annotation.field.TableAttr;
import com.jemmy.framework.auto.page.type.FieldType;
import com.jemmy.framework.controller.EntityKey;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;

@Entity
@EntityAttr("数据收集")
public class Collect extends EntityKey {

    @FieldAttr("标题")
    private String title;

    @TableAttr(width = 500)
    @FieldAttr(value = "内容", type = FieldType.Textarea)
    @Column(columnDefinition = "text")
    private String content;

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }
}
