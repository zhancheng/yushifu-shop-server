package com.jemmy.framework.auto.page.entity;

import com.jemmy.framework.auto.page.type.FieldType;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class TableData {

    private String field;

    private String title;

    private FieldType type;

    private Integer width = 200;

    private Boolean sort = false;

    private Integer sequence = 0;

    private String typeName;

    private PageDataConfig config;

    private boolean edit = true;

    public TableData(FieldType type, String field, String title) {
        this.type = type;
        this.field = field;
        this.title = title;
    }

    public TableData() {

    }
}
