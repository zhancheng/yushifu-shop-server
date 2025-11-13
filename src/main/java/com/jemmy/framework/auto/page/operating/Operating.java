package com.jemmy.framework.auto.page.operating;

import com.jemmy.framework.auto.page.entity.CreateData;
import com.jemmy.framework.auto.page.entity.CreateStepData;
import lombok.Getter;
import org.springframework.web.bind.annotation.RequestMethod;

import java.util.List;

@Getter
public class Operating {

    private String title;

    private OperatingType type;

    private Message msg;

    /**
     *  路径修饰符： *{api} = API , *{page} = PAGE
     *  参数修饰符：&{uuid} = entity.uuid
     */
    private String url;

    private String background = "#00b3d9";

    private String color = "#fff";

    private String filter;

    private OperatingConfig config;

    private RequestMethod method = RequestMethod.GET;

    private String success;

    private List<CreateStepData<List<CreateData>>> forms;

    // 是否谨慎操作（二次确认）
    private Boolean cautious = false;

    public Operating(OperatingType type) {
        this.type = type;
    }

    public Operating(OperatingType type, String title) {
        this.title = title;
        this.type = type;
    }

    public Operating(OperatingType type, String title, String url) {
        this.title = title;
        this.url = url;
        this.type = type;
    }

    public Operating(OperatingType type, String title, String url, String filter) {
        this.title = title;
        this.url = url;
        this.type = type;
        this.filter = filter;
    }

    public Operating(OperatingType type, String title, String url, String filter, RequestMethod method) {
        this.title = title;
        this.url = url;
        this.type = type;
        this.filter = filter;
        this.method = method;
    }

    public Operating(OperatingType type, String title, String url, String filter, RequestMethod method, List<CreateStepData<List<CreateData>>> forms) {
        this.title = title;
        this.url = url;
        this.type = type;
        this.filter = filter;
        this.method = method;
        this.forms = forms;
    }

    public Operating(OperatingType type, String title, String url, Message msg) {
        this.title = title;
        this.url = url;
        this.type = type;
        this.msg = msg;
    }

    public Operating(OperatingType type, RequestMethod method, String title, String url, Message msg, String filter) {
        this.title = title;
        this.method = method;
        this.url = url;
        this.type = type;
        this.msg = msg;
        this.filter = filter;
    }

    public Operating(OperatingConfig config, String title, String url, String filter) {
        this.type = config.getType();

        this.config = config;
        this.title = title;
        this.url = url;
        this.filter = filter;
    }

    public Operating() {
    }

    public Operating setUrl(String url) {
        this.url = url;
        return this;
    }

    public Operating setMsg(Message msg) {
        this.msg = msg;
        return this;
    }

    public Operating setType(OperatingType type) {
        this.type = type;
        return this;
    }

    public Operating setTitle(String title) {
        this.title = title;
        return this;
    }

    public Operating setBackground(String background) {
        this.background = background;
        return this;
    }

    public Operating setColor(String color) {
        this.color = color;
        return this;
    }

    public Operating setMethod(RequestMethod method) {
        this.method = method;
        return this;
    }

    public Operating setFilter(String filter) {
        this.filter = filter;
        return this;
    }

    public Operating setConfig(OperatingConfig config) {
        this.config = config;
        return this;
    }

    public Operating setSuccess(String success) {
        this.success = success;
        return this;
    }

    public Operating setCaution(Boolean cautious) {
        this.cautious = cautious;
        return this;
    }

    public Operating setForms(List<CreateStepData<List<CreateData>>> forms) {
        this.forms = forms;
        return this;
    }
}
