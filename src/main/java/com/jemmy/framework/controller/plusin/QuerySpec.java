package com.jemmy.framework.controller.plusin;

import com.jemmy.framework.utils.ClassUtils;
import jakarta.persistence.criteria.*;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.domain.Pageable;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

public class QuerySpec<T> {

    private final List<Function<Root<T>, Predicate>> predicates = new ArrayList<>();
    private final List<String> groupFields = new ArrayList<>();
    private final List<OrderSpec<T>> orderSpecs = new ArrayList<>();

    @Setter
    @Getter
    private Pageable pageable;

    public QuerySpec<T> addPredicate(Function<Root<T>, Predicate> predicateFn) {
        predicates.add(predicateFn);
        return this;
    }

    public QuerySpec<T> addGroupBy(String field) {
        groupFields.add(field);
        return this;
    }

    public QuerySpec<T> addOrderBy(String field, boolean asc) {
        orderSpecs.add(new OrderSpec<>(field, asc));
        return this;
    }

    public Predicate buildPredicate(CriteriaBuilder cb, Root<T> root) {
        if (predicates.isEmpty()) return null;
        return cb.and(predicates.stream().map(f -> f.apply(root)).toArray(Predicate[]::new));
    }

    public List<Expression<?>> buildGroupBy(Root<T> root) {
        return groupFields.stream().map(root::get).collect(Collectors.toList());
    }

    public List<Order> buildOrder(CriteriaBuilder cb, Root<T> root) {
        return orderSpecs.stream().map(os -> os.toOrder(cb, root)).collect(Collectors.toList());
    }

    public <C> void fill(CriteriaQuery<C> cr, Root<T> root, CriteriaBuilder cb) {
        // 获取条件
        Predicate where = buildPredicate(cb, root);
        if (ClassUtils.isExist(where)) {
            cr.where(where);
        }

        // 获取分组
        List<Expression<?>> expressions = buildGroupBy(root);
        if (ClassUtils.isExist(expressions)) {
            cr.groupBy(expressions);
        }
    }

    private static class OrderSpec<T> {
        String field;
        boolean asc;

        OrderSpec(String field, boolean asc) {
            this.field = field;
            this.asc = asc;
        }

        Order toOrder(CriteriaBuilder cb, Root<T> root) {
            return asc ? cb.asc(root.get(field)) : cb.desc(root.get(field));
        }
    }
}
