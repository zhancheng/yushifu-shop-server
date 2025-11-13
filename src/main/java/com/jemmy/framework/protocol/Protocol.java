package com.jemmy.framework.protocol;

import com.jemmy.framework.annotation.EntityAttr;
import com.jemmy.framework.annotation.FieldAttr;
import com.jemmy.framework.auto.page.annotation.field.TableAttr;
import com.jemmy.framework.auto.page.type.FieldType;
import com.jemmy.framework.controller.EntityKey;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;

@Entity
@EntityAttr("协议")
public class Protocol extends EntityKey {

    @FieldAttr(value = "标识符", required = true, unique = true, newest = true)
    private String identifier;

    @FieldAttr(value = "名称", required = true)
    private String name;

    @Column(columnDefinition = "TEXT")
    @FieldAttr(value = "协议内容", type = FieldType.RichText, required = true)
    @TableAttr(disable = true)
    private String content;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getIdentifier() {
        return identifier;
    }

    public void setIdentifier(String identifier) {
        this.identifier = identifier;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }
}
