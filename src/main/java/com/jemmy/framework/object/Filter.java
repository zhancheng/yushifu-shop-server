package com.jemmy.framework.object;

import lombok.Data;

@Data
public class Filter {
    private String key;

    private String operator = "equal";

    private String type = "text";

    private String relation = "and";

    private boolean fuzzy = false;

    private Object value;

    public Filter() {

    }

    public Filter(String key, Object value) {
        this.key = key;
        this.value = value;
    }

}
