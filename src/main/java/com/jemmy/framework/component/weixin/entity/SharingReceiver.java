package com.jemmy.framework.component.weixin.entity;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SharingReceiver {

    private String type;

    private String account;

    private String relation_type;

    public SharingReceiver() {}

    public SharingReceiver(String type, String account, String relation_type) {
        this.type = type;
        this.account = account;
        this.relation_type = relation_type;
    }

}
