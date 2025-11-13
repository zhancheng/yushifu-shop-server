package com.jemmy.framework.controller.plusin;

import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.Root;

import java.util.Map;

public interface CriteriaUpdateCallBack<C, T> {

    void execute(C cr, Root<T> root, CriteriaBuilder cb);

}
