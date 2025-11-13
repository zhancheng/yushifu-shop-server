package com.jemmy.framework.component.user.authorization;

import com.jemmy.framework.annotation.FieldAttr;
import com.jemmy.framework.auto.page.annotation.field.Title;
import com.jemmy.framework.component.json.JemmyJson;
import com.jemmy.framework.controller.EntityKey;
import com.jemmy.framework.converter.ConverterJson;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
public class Authorization extends EntityKey {

    @FieldAttr(unite = true)
    private String entity;

    @Title
    @FieldAttr(unite = true)
    private String name;

    @FieldAttr(unite = true)
    private String value;

    @Convert(converter = ConverterJson.class)
    private JemmyJson data;

    public Authorization() {}

    public Authorization(String entity, String name, String value) {
        this.entity = entity;
        this.name = name;
        this.value = value;
    }

    public Authorization(String entity, String name, String value, JemmyJson data) {
        this.entity = entity;
        this.name = name;
        this.value = value;
        this.data = data;
    }

    public static Authorization create(String entity, String name, String value) {
        Authorization authorization = new Authorization(entity, name, value);
        authorization.save();
        return authorization;
    }
}
