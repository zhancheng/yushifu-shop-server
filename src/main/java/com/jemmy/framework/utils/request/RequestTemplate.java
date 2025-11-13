package com.jemmy.framework.utils.request;

import org.springframework.web.bind.annotation.RequestMethod;

public class RequestTemplate {

    public String url;

    public RequestMethod method;

    public RequestTemplate() {}

    public RequestTemplate(String url, RequestMethod method) {
        this.url = url;
        this.method = method;
    }

}
