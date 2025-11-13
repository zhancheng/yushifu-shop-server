package com.jemmy.framework.component.weixin.wxpay.entity;

import com.jemmy.framework.auto.page.annotation.field.Title;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Sharing {

    private String type;

    @Title
    private String account;

    @Title
    private int amount;

    private String description;

    private String name;

    public Sharing(String type, String account, int amount, String description) {
        this.type = type;
        this.account = account;
        this.amount = amount;
        this.description = description;
    }

    public Sharing() {}
}
