package com.jemmy.framework.auto.document;

import java.util.List;

public class Document {

    private String path;

    private String title;

    private List<String> method;

    private List<ParamDocument> params;

    public Document() {
    }

    public Document(String path, String title, List<String> method) {
        this.path = path;
        this.title = title;
        this.method = method;
    }

    public String getPath() {
        return path;
    }

    public void setPath(String path) {
        this.path = path;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public List<String> getMethod() {
        return method;
    }

    public void setMethod(List<String> method) {
        this.method = method;
    }

    public List<ParamDocument> getParams() {
        return params;
    }

    public void setParams(List<ParamDocument> params) {
        this.params = params;
    }
}
