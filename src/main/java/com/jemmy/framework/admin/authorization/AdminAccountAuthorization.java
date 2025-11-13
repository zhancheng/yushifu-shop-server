package com.jemmy.framework.admin.authorization;

import com.jemmy.framework.controller.EntityKey;
import com.jemmy.framework.converter.ConverterStringList;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import lombok.Data;

import java.util.List;

@Entity
@Data
public class AdminAccountAuthorization extends EntityKey {

    private String accountUuid;

    private String entity;

    private String title;

    @Convert(converter = ConverterStringList.class)
    private List<String> operations;

}
