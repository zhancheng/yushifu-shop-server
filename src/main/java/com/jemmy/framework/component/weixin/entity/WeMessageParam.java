package com.jemmy.framework.component.weixin.entity;

import lombok.Getter;
import lombok.Setter;

import java.util.Map;

@Getter
@Setter
public class WeMessageParam {

    private String template_id;

    private String touser;

    private String page;

    private Map<String, Object> data;

    private String miniprogram_state = "formal";

    private String lang = "zh_CN";

}
