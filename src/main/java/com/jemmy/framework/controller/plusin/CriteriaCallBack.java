package com.jemmy.framework.controller.plusin;

import jakarta.persistence.criteria.CriteriaBuilder;

public interface CriteriaCallBack<T> {

    void execute(QuerySpec<T> spec, CriteriaBuilder cb);

}
