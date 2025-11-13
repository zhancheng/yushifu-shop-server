package com.jemmy.framework.component.order.substance.info;

import com.jemmy.framework.component.order.substance.SubstanceOrderController;

public class OrderInfo {

    private String title;

    private String name;

    private SubstanceOrderController<?, ?, ?> controller;

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public SubstanceOrderController<?, ?, ?> getController() {
        return controller;
    }

    public void setController(SubstanceOrderController<?, ?, ?> controller) {
        this.controller = controller;
    }
}
