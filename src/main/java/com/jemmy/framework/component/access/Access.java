package com.jemmy.framework.component.access;

import com.jemmy.framework.annotation.EntityAttr;
import com.jemmy.framework.annotation.FieldAttr;
import com.jemmy.framework.auto.page.type.select.SelectField;
import com.jemmy.framework.component.statistics.StatisticsEntity;
import com.jemmy.framework.controller.EntityKey;
import jakarta.persistence.Entity;

@Entity
@EntityAttr("访问日志")
@StatisticsEntity(crucial = { AccessTypeCrucial.class, AccessUserCrucial.class, AccessTotalCrucial.class })
public class Access extends EntityKey {

    @FieldAttr(value = "类型", required = true)
    @SelectField(fixed = { "wx-mp:微信小程序", "api:API接口" })
    private String type;

    @FieldAttr("IP")
    private String ip;

    @FieldAttr("路径")
    private String path;

    @FieldAttr("标题")
    private String title;

    @FieldAttr("访问用户ID")
    private String user;

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getIp() {
        return ip;
    }

    public void setIp(String ip) {
        this.ip = ip;
    }

    public String getPath() {
        return path;
    }

    public void setPath(String path) {
        this.path = path;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getUser() {
        return user;
    }

    public void setUser(String user) {
        this.user = user;
    }
}
