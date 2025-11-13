package com.jemmy.framework.controller.plusin;

import com.jemmy.framework.annotation.FieldAttr;
import com.jemmy.framework.controller.EntityKey;
import com.jemmy.framework.exception.ResultException;
import com.jemmy.framework.utils.ClassUtils;
import com.jemmy.framework.utils.SpringBeanUtils;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.query.QueryUtils;
import org.springframework.lang.NonNull;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.support.TransactionCallbackWithoutResult;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class Criteria<T extends EntityKey> {

    private final TransactionTemplate transactionTemplate = new TransactionTemplate(SpringBeanUtils.getBean(PlatformTransactionManager.class));

    private final EntityManager entityManager;

    private final Class<T> clazz;

    public Criteria(Class<T> clazz) {
        this.clazz = clazz;
        this.entityManager = SpringBeanUtils.getBean(EntityManager.class);
    }

    /**
     * 查询列表数据
     */
    public List<T> list(CriteriaCallBack<T> callBack) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<T> cr = cb.createQuery(clazz);
        Root<T> root = cr.from(clazz);

        QuerySpec<T> spec = new QuerySpec<>();
        callBack.execute(spec, cb);
        spec.fill(cr, root, cb);

        TypedQuery<T> query = entityManager.createQuery(cr);

        return query.getResultList();
    }

    /**
     * 查询分页数据
     */
    public Page<T> page(CriteriaCallBack<T> callBack, Pageable pageable) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<T> cr = cb.createQuery(clazz);
        Root<T> root = cr.from(clazz);

        cr.select(root);
        // 获取排序
        cr.orderBy(QueryUtils.toOrders(pageable.getSort(), root, cb));

        QuerySpec<T> spec = new QuerySpec<>();
        callBack.execute(spec, cb);
        spec.fill(cr, root, cb);

        TypedQuery<T> query = entityManager.createQuery(cr);

        // 设置分页
        query.setFirstResult((int) pageable.getOffset());
        query.setMaxResults(pageable.getPageSize());

        // 获取总数
        Long count = count(spec);

        return new PageImpl<>(query.getResultList(), pageable, count);
    }

    /**
     * 指定数据更新
     * @param uuid 记录 UUID
     * @param data map
     */
    public void update(String uuid, Map<String, Object> data) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaUpdate<T> cr = cb.createCriteriaUpdate(clazz);
        Root<T> root = cr.from(clazz);
        // where UUID
        cr.where(cb.equal(root.get("uuid"), uuid));
        // 写入 SQL set
        data.forEach(cr::set);
        // 事务
        transactionTemplate.execute(new TransactionCallbackWithoutResult() {
            @Override
            protected void doInTransactionWithoutResult(@NonNull TransactionStatus status) {
                // 执行更新
                int res = entityManager.createQuery(cr).executeUpdate();
                if (res == 0) {
                    throw new ResultException("Executing update fail!");
                }
            }
        });
    }

    public void update(CriteriaUpdateCallBack<CriteriaUpdate<T>, T> callBack) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaUpdate<T> cr = cb.createCriteriaUpdate(clazz);
        Root<T> root = cr.from(clazz);
        // 通过回调处理条件
        callBack.execute(cr, root, cb);
        // 事务
        transactionTemplate.execute(new TransactionCallbackWithoutResult() {
            @Override
            protected void doInTransactionWithoutResult(@NonNull TransactionStatus status) {
                // 执行更新
                int res = entityManager.createQuery(cr).executeUpdate();
                if (res == 0) {
                    throw new ResultException("Executing update fail!");
                }
            }
        });
    }

    /**
     * 查询总数
     */
    public Long count(CriteriaCallBack<T> callBack) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<Long> countQuery = cb.createQuery(Long.class);
        Root<T> countRoot = countQuery.from(clazz);
        countQuery.select(cb.count(countRoot));

        // 处理条件
        QuerySpec<T> spec = new QuerySpec<>();
        callBack.execute(spec, cb);
        spec.fill(countQuery, countRoot, cb);

        // 获取总数
        return entityManager.createQuery(countQuery).getSingleResult();
    }

    /**
     * 查询总数
     */
    protected Long count(QuerySpec<T> spec) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<Long> countQuery = cb.createQuery(Long.class);
        Root<T> countRoot = countQuery.from(clazz);
        countQuery.select(cb.count(countRoot));

        spec.fill(countQuery, countRoot, cb);

        return entityManager.createQuery(countQuery).getSingleResult();
    }
}
