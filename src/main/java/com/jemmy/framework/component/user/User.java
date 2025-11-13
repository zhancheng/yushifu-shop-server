package com.jemmy.framework.component.user;

import com.jemmy.framework.annotation.FieldAttr;
import com.jemmy.framework.auto.api.annotation.WebFilter;
import com.jemmy.framework.auto.page.annotation.StepAttr;
import com.jemmy.framework.auto.page.annotation.field.CreateAttr;
import com.jemmy.framework.auto.page.annotation.field.TableAttr;
import com.jemmy.framework.auto.page.annotation.field.Title;
import com.jemmy.framework.auto.page.type.select.SelectField;
import com.jemmy.framework.component.password.Password;
import com.jemmy.framework.component.resources.ResourceAttr;
import com.jemmy.framework.component.resources.image.ResourceImage;
import com.jemmy.framework.component.user.authorization.Authorization;
import com.jemmy.framework.controller.EntityKey;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.MappedSuperclass;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@MappedSuperclass
@EntityListeners(AuditingEntityListener.class)
public class User extends EntityKey {

    @Title
    @TableAttr(sequence = 1)
    @CreateAttr(disable = true)
    @FieldAttr(value = "用户ID", search = true, unique = true)
    private String uid;

    @TableAttr(sequence = 2)
    @StepAttr(name = "info", title = "基本信息", sequence = 1)
    @Title
    @FieldAttr(value = "用户名", required = true, search = true)
    private String username;

    @WebFilter
    @CreateAttr(disable = true)
    @FieldAttr("密码")
    @TableAttr(disable = true)
    @OneToOne
    private Password password;

    @CreateAttr(disable = true)
    @FieldAttr("电话国家代码")
    private String code;

    @Title
    @CreateAttr(disable = true)
    @FieldAttr(value = "手机号码", unite = true, search = true)
    private String phone;

    @CreateAttr(disable = true)
    @TableAttr(disable = true)
    private String avatarUrl;

    @OneToOne
    @ResourceAttr
    @FieldAttr("头像")
    private ResourceImage avatar;

    @WebFilter
    @CreateAttr(disable = true)
    @FieldAttr("注册IP")
    private String ip;

    @FieldAttr("国家")
    @CreateAttr(disable = true)
    private String country;

    @FieldAttr("省份")
    @CreateAttr(disable = true)
    private String province;

    @FieldAttr("城市")
    @CreateAttr(disable = true)
    private String city;

    @CreateAttr(disable = true)
    @FieldAttr("性别")
    @SelectField(fixed = {"未知", "男", "女"})
    private Integer gender;

    @TableAttr(edit = false)
    @CreateAttr(disable = true)
    @FieldAttr(value = "是否登录", filter = true)
    private Boolean login = false;

    @CreateAttr(disable = true)
    @FieldAttr("是否启用")
    private Boolean enable = true;

    @CreateAttr(disable = true)
    @FieldAttr("积分")
    private Long points = 0L;

    @OneToMany
    @WebFilter
    @FieldAttr("已授权登录列表")
    private List<Authorization> authorization = new ArrayList<>();

    public String getAuthorizationValue(String name) {
        return authorization.stream().filter(item -> item.getName().equals(name)).findFirst().map(Authorization::getValue).orElse(null);
    }

    public void addAuthorization(Authorization authorization) {
        this.authorization.add(authorization);
    }
}
