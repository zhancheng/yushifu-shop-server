package com.jemmy.framework.component.user;

import com.jemmy.framework.auto.page.type.select.SelectFilter;
import com.jemmy.framework.controller.plusin.QuerySpec;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Root;

public class LoginFilter implements SelectFilter {

    @Override
    public void begin(QuerySpec<?> spec, CriteriaBuilder cb) {
        spec.addPredicate(root -> cb.equal(root.get("login"), true));
    }
}
