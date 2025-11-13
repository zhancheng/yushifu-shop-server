package com.jemmy.framework.component.domain;

import com.jemmy.framework.annotation.EntityAttr;
import com.jemmy.framework.annotation.FieldAttr;
import com.jemmy.framework.auto.page.annotation.field.TableAttr;
import com.jemmy.framework.auto.page.type.select.SelectField;
import com.jemmy.framework.controller.EntityKey;
import com.jemmy.framework.converter.ConverterStringList;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;

import java.util.List;

@Entity
@EntityAttr("域名配置")
public class Domain extends EntityKey {

    @FieldAttr(value = "域名", required = true)
    @TableAttr(width = 300)
    private String host;

    @FieldAttr("权限列表")
    @SelectField(variable = HostAuthority.class)
    @Convert(converter = ConverterStringList.class)
    private List<String> authorityList;

    public String getHost() {
        return host;
    }

    public void setHost(String host) {
        this.host = host;
    }

    public List<String> getAuthorityList() {
        return authorityList;
    }

    public void setAuthorityList(List<String> authorityList) {
        this.authorityList = authorityList;
    }
}
