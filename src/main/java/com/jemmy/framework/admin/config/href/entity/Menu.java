package com.jemmy.framework.admin.config.href.entity;

import lombok.Data;

import java.util.List;

@Data
public class Menu {
    private String entity;

    private String icon;

    private String href;

    private String name;

    private String root;

    private List<Menu> child;

    private String type;

}
