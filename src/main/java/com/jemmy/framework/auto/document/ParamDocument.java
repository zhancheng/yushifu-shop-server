package com.jemmy.framework.auto.document;

public class ParamDocument {

    private String name;

    private String title;

    private String type;

    private boolean required;

    public ParamDocument() {
    }

    public ParamDocument(String name, String title, String type, boolean required) {
        this.name = name;
        this.title = title;
        this.type = type;
        this.required = required;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public boolean getRequired() {
        return required;
    }

    public void setRequired(boolean required) {
        this.required = required;
    }
}
