package com.jemmy.framework.controller;

import com.jemmy.framework.annotation.FieldAttr;
import com.jemmy.framework.component.statistics.StatisticsContinuation;
import com.jemmy.framework.controller.plusin.Export;
import com.jemmy.framework.controller.plusin.backup.Backup;
import com.jemmy.framework.controller.plusin.backup.BackupInterceptor;
import com.jemmy.framework.registrar.ControllerRegistrar;
import com.jemmy.framework.utils.*;
import lombok.Getter;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import java.lang.reflect.Field;
import java.util.List;

public class JpaController<E extends EntityKey, R extends JpaRepository<E>> {

    protected final TransactionTemplate transaction = new TransactionTemplate(SpringBeanUtils.getBean(PlatformTransactionManager.class));

    private Boolean isLock = false;

    protected R repository;

    @Getter
    protected Class<E> entity;

    protected final StatisticsContinuation<E> statistics;

    public Controller<E, R> controller;

    public Export export;

    public JpaController() {
        Class<?> clazz = this.getClass();
        entity = ClassUtils.getGeneric(clazz, 0);

        // 处理字段
        this.processField(clazz, entity);

        repository = ClassUtils.getBean(clazz, 1);
        statistics = new StatisticsContinuation<>(entity);
        controller = new Controller<>(entity, repository, statistics, isLock);
        export = new Export(controller);

        // 添加至注册器
        ControllerRegistrar.add(entity, this);
    }

    /**
     * 判断是否需要启动线程锁
     */
    private void processField(Class<?> clazz, Class<E> entity) {
        if (clazz.isAssignableFrom(ControllerAttr.class) && clazz.getAnnotation(ControllerAttr.class).lock()) {
            isLock = true;
        }

        for (Field field : EntityUtils.getFields(entity)) {
            if (field.isAnnotationPresent(FieldAttr.class)) {
                FieldAttr fieldAttr = field.getAnnotation(FieldAttr.class);
                // 唯一 或者 合并唯一
                if (fieldAttr.unique() || fieldAttr.unite()) {
                    isLock = true;
                }
            }

            // 判断字段是否需要备份
            if (field.isAnnotationPresent(Backup.class)) {
                // 判断字段是否为 List
                if (List.class.isAssignableFrom(field.getType())) {
                    // 获取 List 类型
                    Class<?> type = ListUtils.getGenericType(field);
                    // 判断 List 类型是否为 EntityKey
                    if (EntityKey.class.isAssignableFrom(type)) {
                        BackupInterceptor.addTable(StringUtils.toUnderline(type.getSimpleName()));
                    }
                } else if (EntityKey.class.isAssignableFrom(field.getType())) {
                    BackupInterceptor.addTable(EntityUtils.getTableName(field.getType()));
                }
            }
        }
    }
}

