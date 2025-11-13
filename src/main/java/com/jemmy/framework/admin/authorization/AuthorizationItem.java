package com.jemmy.framework.admin.authorization;

import lombok.Data;

import java.util.List;

@Data
public class AuthorizationItem {

    private String entity;

    private String title;

    private List<String> operations;

    public AuthorizationItem(String entity, String title, List<String> operations) {
        this.entity = entity;
        this.title = title;
        this.operations = operations;
    }

}
