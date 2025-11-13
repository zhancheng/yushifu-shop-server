package com.jemmy.framework.utils;

import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;

import java.util.List;
import java.util.Map;

public class QueryExample<T> {

    private EntityManager entityManager;
    private Class<T> entityClass;

    public QueryExample(EntityManager entityManager, Class<T> entityClass) {
        this.entityManager = entityManager;
        this.entityClass = entityClass;
    }

    /**
     * 分页查询
     *
     * @param page        当前第几页
     * @param pageSize    分页大小
     * @param queryParams 查询条件
     * @return list
     */
    public List<T> getEntitiesByParams(int page, int pageSize, Map<String, Object> queryParams) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<T> query = cb.createQuery(entityClass);
        Root<T> root = query.from(entityClass);

        // 构建动态查询条件
        Predicate[] predicates = new Predicate[queryParams.size()];
        int i = 0;
        for (Map.Entry<String, Object> entry : queryParams.entrySet()) {
            predicates[i] = cb.equal(root.get(entry.getKey()), entry.getValue());
            i++;
        }
        // 默认时间排序
        query.where(predicates).orderBy(cb.desc(root.get("createdDate")));

        TypedQuery<T> typedQuery = entityManager.createQuery(query);

        // 设置分页
        typedQuery.setFirstResult(page * pageSize);
        typedQuery.setMaxResults(pageSize);

        return typedQuery.getResultList();
    }

    /**
     * 获取总数
     *
     * @param queryParams 查询条件
     * @return 输出总条数
     */
    public long getCountByByParams(Map<String, Object> queryParams) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<Long> query = cb.createQuery(Long.class);
        Root<T> root = query.from(entityClass);

        // 构建动态查询条件
        Predicate[] predicates = new Predicate[queryParams.size()];
        int i = 0;
        for (Map.Entry<String, Object> entry : queryParams.entrySet()) {
            predicates[i] = cb.equal(root.get(entry.getKey()), entry.getValue());
            i++;
        }
        query.where(predicates);

        query.select(cb.count(root));

        return entityManager.createQuery(query).getSingleResult();
    }

    public long getCountByByParams(List<QueryParameter> queryParams) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<Long> query = cb.createQuery(Long.class);
        Root<T> root = query.from(entityClass);

        // 构建动态查询条件
        Predicate predicates = cb.conjunction();
        for (QueryParameter parameter : queryParams) {
            Predicate condition = buildCondition(cb, root, parameter.getAttributeName(), parameter.getAttributeValue(), parameter.getOperation());
            predicates = cb.and(predicates, condition);
        }
        query.where(predicates);

        query.select(cb.count(root));

        return entityManager.createQuery(query).getSingleResult();
    }

    public List<T> getEntitiesByParams(int page, int pageSize, List<QueryParameter> queryParams) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<T> query = cb.createQuery(entityClass);
        Root<T> root = query.from(entityClass);

        // 构建动态查询条件
        Predicate predicates = cb.conjunction();
        for (QueryParameter parameter : queryParams) {
            Predicate condition = buildCondition(cb, root, parameter.getAttributeName(), parameter.getAttributeValue(), parameter.getOperation());
            predicates = cb.and(predicates, condition);
        }

        // 默认时间排序
        query.where(predicates).orderBy(cb.desc(root.get("createdDate")));

        TypedQuery<T> typedQuery = entityManager.createQuery(query);

        // 设置分页
        typedQuery.setFirstResult((page - 1) * pageSize);
        typedQuery.setMaxResults(pageSize);

        return typedQuery.getResultList();
    }

    private Predicate buildCondition(CriteriaBuilder cb, Root<T> root, String key, Object value, OperationEnum operation) {
        if (OperationEnum.EQUALS.equals(operation)) {
            return cb.equal(root.get(key), value);
        } else if (OperationEnum.NOT_EQUALS.equals(operation)) {
            return cb.notEqual(root.get(key), value);
        } else if (OperationEnum.GREATER_THAN.equals(operation)) {
            return cb.greaterThan(root.get(key), (Comparable) value);
        } else if (OperationEnum.LESS_THAN.equals(operation)) {
            return cb.lessThan(root.get(key), (Comparable) value);
        } else if (OperationEnum.GREATER_THAN_OR_EQUAL.equals(operation)) {
            return cb.greaterThanOrEqualTo(root.get(key), (Comparable) value);
        } else if (OperationEnum.LESS_THAN_OR_EQUAL.equals(operation)) {
            return cb.lessThanOrEqualTo(root.get(key), (Comparable) value);
        } else if (OperationEnum.RANGE.equals(operation) && value instanceof Map) {
            // 构建区间条件
            Map<String, Object> rangeValues = (Map<String, Object>) value;
            Object startValue = rangeValues.get("start");
            Object endValue = rangeValues.get("end");
            if (ClassUtils.isExist(startValue) && ClassUtils.isExist(endValue)) {
                Predicate lowerBound = cb.greaterThanOrEqualTo(root.get(key), (Comparable) startValue);
                Predicate upperBound = cb.lessThanOrEqualTo(root.get(key), (Comparable) endValue);
                return cb.and(lowerBound, upperBound);
            }
        } else if (OperationEnum.BETWEEN.equals(operation) && value instanceof Map) {
            // 区间查询
            Map<String, Object> rangeValues = (Map<String, Object>) value;
            Object startValue = rangeValues.get("start");
            Object endValue = rangeValues.get("end");
            if (ClassUtils.isExist(startValue) && ClassUtils.isExist(endValue)) {
                Predicate betweenCondition = cb.between(root.get(key), (Comparable) startValue, (Comparable) endValue);
                return betweenCondition;
            }
        } else if (OperationEnum.LIKE.equals(operation)) {
            // 模糊查询
            return cb.like(root.get(key).as(String.class), "%" + value + "%");
        }
        // 添加其他操作符的条件构建逻辑

        // 默认情况下使用 "equals" 操作
        return cb.equal(root.get(key), value);
    }

    public enum OperationEnum {
        EQUALS, NOT_EQUALS, GREATER_THAN, LESS_THAN, GREATER_THAN_OR_EQUAL, LESS_THAN_OR_EQUAL, RANGE, BETWEEN, LIKE
    }

    /**
     * 查询构建
     */
    public static class QueryParameter {
        private String attributeName;
        private Object attributeValue;
        private OperationEnum operation = OperationEnum.EQUALS; // 默认值为 "equals";

        public QueryParameter(String attributeName, Object attributeValue) {
            this.attributeName = attributeName;
            this.attributeValue = attributeValue;
        }

        public QueryParameter(String attributeName, Object attributeValue, OperationEnum operation) {
            // 默认构造函数
            this(attributeName, attributeValue);
            if (ClassUtils.isExist(operation)) {
                this.operation = operation;
            }
        }

        public String getAttributeName() {
            return attributeName;
        }

        public void setAttributeName(String attributeName) {
            this.attributeName = attributeName;
        }

        public Object getAttributeValue() {
            return attributeValue;
        }

        public void setAttributeValue(Object attributeValue) {
            this.attributeValue = attributeValue;
        }

        public OperationEnum getOperation() {
            return operation;
        }

        public void setOperation(OperationEnum operation) {
            this.operation = operation;
        }
    }

}
