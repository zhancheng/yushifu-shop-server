package com.jemmy.framework.component.user.sign_in;

import com.jemmy.framework.annotation.FieldAttr;
import com.jemmy.framework.auto.api.annotation.WebFilter;
import com.jemmy.framework.controller.EntityKey;
import jakarta.persistence.Entity;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
public class SignIn extends EntityKey {

    @WebFilter
    @FieldAttr("用户实体")
    private String userEntity;

    @WebFilter
    @FieldAttr("用户ID")
    private String userUuid;

    public SignIn() {}

    public SignIn(String userEntity, String userUuid) {
        this.userEntity = userEntity;
        this.userUuid = userUuid;
    }

}
