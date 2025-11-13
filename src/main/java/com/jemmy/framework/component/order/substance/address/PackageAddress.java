package com.jemmy.framework.component.order.substance.address;

import com.jemmy.framework.annotation.FieldAttr;
import com.jemmy.framework.auto.api.annotation.WebFilter;
import com.jemmy.framework.auto.page.annotation.field.Title;
import com.jemmy.framework.controller.EntityKey;
import com.jemmy.framework.user.User;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Getter
@Setter
@Entity
@Inheritance(strategy = InheritanceType.TABLE_PER_CLASS)
public class PackageAddress extends EntityKey {

    @Title
    @FieldAttr(value = "姓名", required = true)
    private String name;

    @Title
    @FieldAttr(value = "手机号码", required = true)
    private String phone;

    // 省
    @Title
    @FieldAttr(value = "省份", required = true)
    private String province;

    // 城市
    @Title
    @FieldAttr(value = "城市", required = true)
    private String city;

    // 区县
    @Title
    @FieldAttr(value = "区县", required = true)
    private String district;

    // 镇
    @Title
    @FieldAttr(value = "镇")
    private String street;

    // 详细地址
    @Title
    @FieldAttr(value = "详细地址", required = true)
    private String address;

    @FieldAttr(value = "纬度", required = true)
    private Double latitude;

    @FieldAttr(value = "经度", required = true)
    private Double longitude;

    @ManyToOne
    @WebFilter
    @FieldAttr(value = "用户", required = true)
    private User user;

    // 默认地址
    private boolean def;

    public String getFullAddress() {
        // 拼接地址且允许有空值
        return Stream.of(province, city, district, street, address)
                .filter(Objects::nonNull)  // 过滤掉 null 值
                .collect(Collectors.joining());
    }
}
