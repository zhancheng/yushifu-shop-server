package com.jemmy.framework.component.location;

import com.jemmy.framework.auto.page.annotation.field.Title;
import com.jemmy.framework.component.json.JemmyJson;
import com.jemmy.framework.controller.EntityKey;
import jakarta.persistence.Entity;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
public class Address extends EntityKey {

    private String adcode;

    // 国家
    private String country;

    // 省
    private String province;

    // 城市
    private String city;

    // 区县
    private String district;

    // 镇
    private String street;

    // 详细地址
    @Title
    private String address;

    // 纬度
    private Double latitude;

    // 经度
    private Double longitude;

    @Override
    public String toString() {
        return JemmyJson.toJSONString(this);
    }
}
