package com.jemmy.framework.component.user.point;

import com.jemmy.framework.annotation.FieldAttr;
import com.jemmy.framework.auto.api.annotation.WebFilter;
import com.jemmy.framework.controller.EntityKey;
import jakarta.persistence.Entity;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
@Entity
public class UserPoint extends EntityKey {

    @WebFilter
    @FieldAttr("用户实体")
    private String userEntity;

    @WebFilter
    @FieldAttr("用户ID")
    private String userUuid;

    @FieldAttr("积分")
    private Long point;

    @FieldAttr("备注")
    private String remark;

}
