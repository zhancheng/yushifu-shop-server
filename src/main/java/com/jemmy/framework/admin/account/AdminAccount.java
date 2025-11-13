package com.jemmy.framework.admin.account;

import com.jemmy.framework.annotation.EntityAttr;
import com.jemmy.framework.annotation.FieldAttr;
import com.jemmy.framework.auto.api.annotation.WebFilter;
import com.jemmy.framework.auto.page.annotation.StepAttr;
import com.jemmy.framework.auto.page.annotation.field.CreateAttr;
import com.jemmy.framework.auto.page.annotation.field.TableAttr;
import com.jemmy.framework.auto.page.type.FieldType;
import com.jemmy.framework.auto.page.type.select.SelectField;
import com.jemmy.framework.component.password.Password;
import com.jemmy.framework.component.resources.ResourceAttr;
import com.jemmy.framework.component.resources.image.ResourceImage;
import com.jemmy.framework.controller.EntityKey;
import com.jemmy.framework.converter.ConverterStringList;
import com.sun.istack.NotNull;
import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.OneToOne;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Setter
@Getter
@Entity
@EntityAttr(value = "管理员")
public class AdminAccount extends EntityKey {

    @FieldAttr("头像")
    @ResourceAttr
    @OneToOne
    private ResourceImage avatar;

    @FieldAttr(value = "用户名", required = true, search = true, unique = true)
    private String username;

    @WebFilter
    @FieldAttr(value = "密码", required = true)
    @TableAttr(disable = true)
    @CreateAttr(edit = false)
    @OneToOne
    private Password password;

    @NotNull
    @FieldAttr(value = "用户等级", required = true)
    @SelectField(fixed = {"超级用户", "普通用户"})
    @StepAttr(name = "grade", title = "选择用户等级")
    private Integer grade;

    @FieldAttr(value = "描述", search = true)
    private String description;

    @FieldAttr(value = "电子邮箱", search = true)
    private String email;

}
