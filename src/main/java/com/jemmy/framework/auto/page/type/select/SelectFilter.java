package com.jemmy.framework.auto.page.type.select;

import com.jemmy.framework.controller.plusin.QuerySpec;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Root;

public interface SelectFilter {

    default void begin(QuerySpec<?> spec, CriteriaBuilder cb) {
    }

}
