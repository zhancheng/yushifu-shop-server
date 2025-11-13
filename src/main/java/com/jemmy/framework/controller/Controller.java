package com.jemmy.framework.controller;

import com.jemmy.framework.annotation.FieldAttr;
import com.jemmy.framework.component.password.Password;
import com.jemmy.framework.component.password.PasswordController;
import com.jemmy.framework.component.statistics.StatisticsContinuation;
import com.jemmy.framework.controller.plusin.Criteria;
import com.jemmy.framework.controller.plusin.backup.Backup;
import com.jemmy.framework.controller.plusin.backup.BackupStrategy;
import com.jemmy.framework.data.sql.entity.condition.Condition;
import com.jemmy.framework.exception.ResultException;
import com.jemmy.framework.object.Filter;
import com.jemmy.framework.registrar.ControllerRegistrar;
import com.jemmy.framework.utils.*;
import com.jemmy.framework.utils.result.Result;
import com.jemmy.framework.utils.result.ResultCode;
import jakarta.persistence.EntityManager;
import jakarta.persistence.Query;
import org.springframework.core.env.Environment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.validation.BindingResult;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.util.*;

public class Controller<E extends EntityKey, R extends JpaRepository<E>> extends QuerySentence<E> {

    public final TransactionTemplate transaction = new TransactionTemplate(SpringBeanUtils.getBean(PlatformTransactionManager.class));

    // 是否为更新模式
    private final static Boolean isUpdate = Objects.equals(SpringBeanUtils.getBean(Environment.class).getProperty("spring.jpa.hibernate.ddl-auto"), "update");

    public final LockMap<String> keyLock = LockMap.forLargeKeySet();
    public final EntityManager entityManager = SpringBeanUtils.getBean(EntityManager.class);

    public final Criteria<E> criteria;

    private List<String> searchField;

    private final StatisticsContinuation<E> statistics;

    protected final R repository;

    protected final Class<E> entity;

    private Boolean isLock = false;
    private String lockName;

    public Controller(Class<E> entity, R repository, StatisticsContinuation<E> statistics, Boolean isLock) {
        super(entity);

        this.entity = entity;
        this.repository = repository;
        this.statistics = statistics;
        this.criteria = new Criteria<>(entity);

        // 判断是否需要加锁
        if (isLock) {
            this.isLock = true;
            this.lockName = entity.getName();
        }

        // 更新数据表，写入搜索字段
        this.updateTable();
    }

    public Result<List<String>> saveAll(List<E> es) {
        List<E> list = repository.saveAll(es);
        List<String> res = new ArrayList<>();

        for (E e : list) {
            res.add(e.getUuid());
        }

        return Result.<List<String>>HTTP200().setData(res);
    }

    /**
     * 检查实体并保存
     * @param entity 实体
     * @param bindingResult 事务
     * @return 实体
     */
    public Result<String> save(E entity, BindingResult bindingResult) {
        if (ErrorUtils.hasErrors(bindingResult)) {
            return ErrorUtils.getStatus(bindingResult);
        }

        return save(entity);
    }

    public Result<String> save(E entity) {
        try {
            if (isLock) keyLock.lock(lockName + "-Save");

            String uuid = entity.getUuid();

            // 处理字段值
//        try {
//            this.processFieldValue(entity);
//        } catch (IllegalAccessException e) {
//            throw new RuntimeException(e);
//        }

            if (!StringUtils.isBlank(uuid)) {
                return update(uuid, entity);
            }

            Result<E> result = this.checkSave(entity);

            if (result.isBlank()) {
                return result.toObject();
            }

            // 统计
            statistics.add(entity);

            return Result.<String>HTTP200().setData(result.getData().getUuid());
        } catch (InterruptedException e) {
            return Result.<String>HTTP500("Thread lock exception").putMessage(e.getMessage());
        } finally {
            if (isLock) keyLock.unlock(lockName + "-Save");
        }
    }

    public E onlySave(E entity) {
        // 统计
        statistics.add(entity);

        return repository.save(entity);
    }

    public E onlyUpdate(E entity) {
        if (StringUtils.isBlank(entity.getUuid())) {
            return onlySave(entity);
        }

        Result<E> result = this.findByUuid(entity.getUuid());

        if (result.isBlank()) {
            return onlySave(entity);
        }

        return onlySave(EntityUtils.assign(result.getData(), entity));
    }

    public E onlySave(Object entity) {
        return repository.saveAndFlush((E) entity);
    }

    public Result<E> callbackSave(E entity) {
        return ParamUtils.callbackSave(entity);
    }

    public Result<String> save(E entity, String id, BindingResult bindingResult) {
        if (ErrorUtils.hasErrors(bindingResult)) {
            return ErrorUtils.getStatus(bindingResult);
        }

        return save(entity, id);
    }

    public Result<String> save(E entity, String id) {
        if (StringUtils.isBlank(id)) {
            return save(entity);
        }

        Field field = AnnotationUtils.getField(entity.getClass(), FieldAttr.class);

        if (field == null) {
            return new Result<String>(ResultCode.HTTP400).putMessage("No corresponding linked list");
        }

        // 获取注解
        FieldAttr entityController = field.getAnnotation(FieldAttr.class);

        // JPA 控制器
        JpaController<?, ?> jpaController = SpringBeanUtils.getBean(entityController.controller());

        // 根据 uuid 获取实体
        Result<?> result = jpaController.controller.findByUuid(id);

        if (result.getStatus() != 200) {
            return result.toObject();
        }

        // 设置属性
        EntityUtils.setAttribute(entity, field.getName(), result.getData());

        return save(entity);
    }

    public Result<String> update(E entity) {
        return this.update(entity.getUuid(), entity);
    }

    public Result<String> update(String uuid, E entity) {
        E e = repository.findByUuid(uuid);

        if (e == null) {
            return Result.of(ResultCode.HTTP404);
        }

//        entity.setId(e.getId());
        entity.setUuid(uuid);

        if (entity.getStatus() == null) {
            entity.setStatus(e.getStatus());
        }

        return ParamUtils.save(entity);
    }

    public Result<E> callbackUpdate(String uuid, E entity) {
        E e = repository.findByUuid(uuid);

        if (e == null) {
            return Result.of(ResultCode.HTTP404);
        }

//        entity.setId(e.getId());
        entity.setUuid(uuid);

        if (entity.getStatus() == null) {
            entity.setStatus(e.getStatus());
        }

        repository.save(entity);

        return Result.<E>of(ResultCode.HTTP200).setData(entity);
    }

    /**
     * 根据 uuid 查找内容
     * @param uuid uuid
     * @return 实体
     */
    public Result<E> findByUuid(String uuid) {
        if (StringUtils.isBlank(uuid)) {
            return Result.<E>of(ResultCode.HTTP400).putMessage(this.entity.getSimpleName() + " uuid is required");
        }

        return examineFind(repository.findByUuid(uuid));
    }

    public Result<E> examineFind(E entity) {
        if (entity == null) {
            return Result.of(ResultCode.HTTP404);
        }
        return Result.<E>of(ResultCode.HTTP200).setData(entity);
    }

    public Result<Page<E>> findAllToPage(Integer page, Integer size) {
        Page<E> pageEntity = repository.findAllByStatus(1, PageRequest.of(page, size, Sort.Direction.DESC, "createdDate"));

        return Result.<Page<E>>of(ResultCode.HTTP200).setData(pageEntity);
    }

    public Result<List<E>> findAll() {
        List<E> list = repository.findAllByStatus(1);

        return Result.<List<E>>of(ResultCode.HTTP200).setData(list);
    }

    public Result<Object> deleteAndUpdateByUuid(String deleteId, String updateId) {

        for (Map<String, String> item : repository.getSqlInformation(getTableName())) {
            String sql = "update " + item.get("TABLE_NAME") + " SET " + item.get("COLUMN_NAME") + " = '" + updateId + "' where " + item.get("COLUMN_NAME") + " = '" + deleteId + "'";

            entityManager.createNativeQuery(sql);
        }

        try {
            repository.deleteByUuid(deleteId);
        } catch (Exception e) {
            return Result.of(ResultCode.HTTP400).putMessage(e.getMessage());
        }

        return Result.of(ResultCode.HTTP200);
    }

    public Result<?> hide(String uuid) {
        Result<E> result = findByUuid(uuid);

        if (result.isBlank()) {
            return result.toObject();
        }

        return this.hide(result.getData());
    }

    public Result<?> hide(E entity) {
        entity.setStatus(4);

        return this.save(entity).setData(null);
    }

    public Result<?> delete(String uuid) {
        // 查找并置空所有关联的记录
        for (Map<String, String> item : repository.getSqlInformation(StringUtils.toUnderline(this.entity.getSimpleName()))) {
            try {
                super.update(item.get("TABLE_NAME"), item.get("COLUMN_NAME"), null, String.format("%s = '%s'", item.get("COLUMN_NAME"), uuid));
            } catch (Exception ignored) {}
        }

        try {
            repository.deleteByUuid(uuid);
        } catch (Exception e) {
            return Result.HTTP400(e.getMessage());
        }

        return Result.HTTP200();
    }

    public Result<?> deleteByUuid(String uuid) {
        return this.delete(uuid);
    }

    public Result<Boolean> existsByUuid(String uuid) {
        return Result.<Boolean>of(ResultCode.HTTP200).setData(repository.existsByUuid(uuid));
    }

    public Result<?> hideByUuid(String uuid) {
        Result<E> result = findByUuid(uuid);

        if (result.isBlank()) {
            return result;
        }

        E e = result.get();
        // 设置状态值
        e.setStatus(4);
        // 保存并返回结果
        return save(e);
    }

    public Result<List<E>> findCustomizes(String key, Object val) {
        return findCustomizes(key, val, false);
    }

    public Result<List<E>> findCustomizes(String key, Object val, boolean isFuzzy) {
        // 值为实体类时，查询主键
        if (val instanceof EntityKey) {
            val = ((EntityKey) val).getUuid();
        }

        StringBuilder sb = new StringBuilder();

        sb.append("select * from ").append(getTableName()).append(" where ").append(StringUtils.toUnderline(key));

        if (isFuzzy) {
            sb.append(" like ").append(val instanceof String ? ("\"%" + val +"%\"") : "%" + val + "%");
        } else {
            sb.append(" = ").append(val instanceof String ? ("\"" + val +"\"") : val);
        }

        Query query = entityManager.createNativeQuery(sb.toString(), this.entity);

        try {
            List<E> list = (List<E>) query.getResultList();

            if (list.size() > 0) {
                return Result.<List<E>>of(ResultCode.HTTP200).setData(list);
            }
        } catch (Exception ignored) { }

        return Result.of(ResultCode.HTTP404);
    }

    public Result<E> findCustomize(String key, Object val) {
        return this.findCustomize(key, val, false);
    }

    public Result<E> findCustomize(String key, Object val, boolean isFuzzy) {
        Result<List<E>> result = findCustomizes(key, val, isFuzzy);

        if (result.isNormal()) {
            return Result.<E>of(ResultCode.HTTP200).setData(result.getData().get(0));
        }

        return result.toObject();
    }

    public Result<E> findCustomize(List<Filter> filter) {
        Result<List<E>> result = findCustomizes(filter);

        if (result.isNormal()) {
            return Result.<E>of(ResultCode.HTTP200).setData(result.getData().get(0));
        }

        return result.toObject();
    }

    public Result<List<E>> findCustomizes(List<Filter> filters) {
        StringBuilder sb = new StringBuilder();

        List<Filter> filterList = new ArrayList<>(ClassUtils.isBlank(filters) ? new ArrayList<>() : filters);
        // 增加状态值条件
        filterList.add(new Filter("status", 1));

        for (var i = 0; i < filterList.size(); i++) {
            Filter filter = filterList.get(i);

            if (i > 0) {
                sb.append(" and ");
            }

            Object val = filter.getValue();

            // 值为实体类时，查询主键
            if (val instanceof EntityKey) {
                val = ((EntityKey) val).getUuid();
            }

            if (val instanceof List) {
                sb.append("(");
                for (int j = 0, s = ((List<?>) val).size(); j < s; j++) {
                    Object item = ((List<?>) val).get(j);
                    sb.append(this.processFilter(item, filter));
                    if (j < s - 1) {
                        sb.append(filter.getRelation().equals("and") ? " and " : " or ");
                    }
                }
                sb.append(")");
            } else {
                sb.append(this.processFilter(val, filter));
            }
        }

        // 根据创建时间倒序
        sb.append(" order by created_date desc");

        return findCustomize(sb.toString());
    }

    public Result<List<E>> findCustomize(String filter) {
        Query query = entityManager.createNativeQuery("select * from " + getTableName() + " where " + filter, this.entity);

        try {
            List<E> list = (List<E>) query.getResultList();

            if (list != null && list.size() > 0) {
                return Result.<List<E>>of(ResultCode.HTTP200).setData(list);
            }
        } catch (Exception ignored) {}

        return Result.of(ResultCode.HTTP404);
    }

    /**
     * 数据库查询
     * @param sql sql语句
     * @return 结果
     */
    public List<?> query(String sql) {
        Query query = entityManager.createNativeQuery(sql);

        // 返回结果列表
        return query.getResultList();
    }

    /**
     * 数据库更新
     * @param sql sql语句
     */
    public void update(String sql) {
        super.update(sql);
    }

    /**
     * 搜索，返回 Page 实体
     * @param page 当前页面
     * @param size 页面长度
     * @param search 搜索文本
     * @return Page
     */
    public Result<Page<E>> searchToPage(Integer page, Integer size, String search, Condition... conditions) {
        if (ClassUtils.isBlank(searchField)) {
            return Result.<Page<E>>of(ResultCode.HTTP500).setMessage("当前数据表尚未开启搜索模块");
        }

        return new Result<Page<E>>(ResultCode.HTTP200).setData(super.searchToPage(searchField, search, page, size, conditions));
    }

    /**
     * 搜索，返回实体列表
     * @param search 搜索文本
     * @return List
     */
    public Result<List<E>> search(String search) {
        if (ClassUtils.isBlank(searchField)) {
            return Result.<List<E>>of(ResultCode.HTTP500).setMessage("当前数据表尚未开启搜索模块");
        }

        return Result.<List<E>>of(ResultCode.HTTP200).setData(super.search(searchField, search));
    }

    /**
     * 搜索，返回 Page 实体
     * @param page 当前页面
     * @param limit 页面长度
     * @param search 搜索文本
     * @return Page
     */
    public Result<Page<E>> searchToPage(Integer page, Integer limit, String search, List<Filter> filter) {
        if (ClassUtils.isBlank(searchField)) {
            return Result.<Page<E>>of(ResultCode.HTTP500).setMessage("当前数据表尚未开启搜索模块");
        }

        List<E> searchResults = super.searchAndWheres(searchField, search, filter);

        return new Result<Page<E>>(ResultCode.HTTP200).setData(new ListPage<>(searchResults, PageRequest.of(page, limit, Sort.Direction.DESC, "createdDate")));
    }

    /**
     * 查找所有过滤数据
     * @param page 页码
     * @param limit 条数
     * @param filter 过滤参数
     * @return Page 实体
     */
    public Result<Page<E>> findAllByFilterToPage(Integer page, Integer limit, List<Filter> filter) {
        Result<List<E>> result = findCustomizes(filter);

        if (result.isBlank()) {
            return Result.<Page<E>>HTTP200().setData(new PageImpl<>(Collections.emptyList()));
        }

        List<E> data = result.getData();

        if (data.isEmpty()) {
            return Result.<Page<E>>HTTP200().setData(new PageImpl<>(Collections.emptyList()));
        }

        Page<E> pages = new PageImpl<>(data, PageRequest.of(page, limit, Sort.Direction.DESC, "createdDate"), data.size());

        return Result.<Page<E>>of(ResultCode.HTTP200).setData(pages);
    }

    /**
     * Web -> 查找实体，状态值需为 1
     * @param uuid id
     * @return 实体
     */
    public Result<E> findByUuidToWeb(String uuid) {
        return this.examineFind(repository.findByUuidAndStatus(uuid, 1));
    }

    /**
     * 获取实体
     * @return 实体
     */
    public Class<E> getEntity() {
        return entity;
    }

    private void updateTable() {
        List<String> fields = new ArrayList<>();

        for (Field field : EntityUtils.getFields(entity)) {
            if (field.isAnnotationPresent(FieldAttr.class) && field.getAnnotation(FieldAttr.class).search()) {
                if (EntityKey.class.isAssignableFrom(field.getType())) {
                    fields.add(StringUtils.toUnderline(field.getName() + "Uuid"));
                } else {
                    fields.add(StringUtils.toUnderline(field.getName()));
                }
            }
        }

        if (!fields.isEmpty() && isUpdate) {
            try {
                super.alterIndex("search", "FULLTEXT", String.join(",", fields));
            } catch (Exception ignored) { }
        }

        searchField = fields;
    }

    /**
     * 获取数据表名称
     * @return 表名
     */
    private String getTableName() {
        return EntityUtils.getTableName(entity);
    }

    private Result<E> checkSave(E e) {
        // 保存实体
        return ParamUtils.callbackSave(e);
    }

    /**
     * 处理字段值
     */
    private void processFieldValue(E e) throws IllegalAccessException {
        for (Field field : EntityUtils.getFields(e.getClass())) {
            Class<?> type = field.getType();

            if (type.isAssignableFrom(Password.class)) {

                field.setAccessible(true);
                Password password = (Password) field.get(e);
                PasswordController passwordController = ControllerRegistrar.get(Password.class);

                if (!ClassUtils.isBlank(password.getUuid())) {
                    Result<Password> res = passwordController.controller.findByUuid(password.getUuid());

                    if (res.isBlank()) {
                        throw new ResultException("Error retrieving password entity");
                    }

                    EntityUtils.assign(password, res.getData());

                    // 记录修改密码
                    password = passwordController.change(password, password.getValue());
                } else {
                    password = passwordController.create(password.getValue());
                }

                field.set(e, password);
            }
        }
    }

    public E backup(E entity) {
        return backup(entity, true);
    }

    public E backup(E entity, Boolean parent) {
        if (entity == null) {
            return null;
        }

        try {
            for (Field field : EntityUtils.getFields(entity.getClass())) {
                // 过滤非备份字段
                if (!field.isAnnotationPresent(Backup.class)) {
                    continue;
                }

                Backup backup = field.getAnnotation(Backup.class);

                // 过滤备份策略
                if ((backup.strategy().equals(BackupStrategy.PARENT) && !parent) || (backup.strategy().equals(BackupStrategy.CHILD) && parent)) {
                    continue;
                }

                Class<?> type = field.getType();
                field.setAccessible(true);

                if (EntityKey.class.isAssignableFrom(type)) {
                    EntityKey entityKey = (EntityKey) field.get(entity);

                    if (entityKey != null) {
                        entityKey = entityKey.getController().controller.backup(entityKey, false);

                        field.set(entity, entityKey);
                    }
                } else if (List.class.isAssignableFrom(type) && EntityKey.class.isAssignableFrom(ListUtils.getGenericType(field))) {
                    List<EntityKey> entityKeyList = (List<EntityKey>) field.get(entity);

                    if (entityKeyList != null) {
                        List<EntityKey> entityKeyListNew = new ArrayList<>();

                        for (EntityKey entityKey : entityKeyList) {
                            entityKey = entityKey.getController().controller.backup(entityKey, false);
                            entityKeyListNew.add(entityKey);
                        }

                        field.set(entity, entityKeyListNew);
                    }
                }
            }

            E e = this.entity.getConstructor().newInstance();

            for (Field f : EntityUtils.getFields(e.getClass())) {
                if (f.getName().equals("uuid")) {
                    continue;
                }

                f.setAccessible(true);

                Object value = f.get(entity);

                if (List.class.isAssignableFrom(f.getType()) && value != null) {
                    List<?> list = (List<?>) value;
                    value = new ArrayList<Object>(list);
                }

                f.set(e, value);
            }

            // 设置 uuid 为空
            e.setUuid(null);
            // 设置备份状态
            e.setBackup(true);
            // 设置原始 uuid
            e.setOriginal(entity.getUuid());
            // 保存
            repository.save(e);

            return e;
        } catch (IllegalAccessException | NoSuchMethodException | InvocationTargetException | InstantiationException e) {
            throw new RuntimeException(e);
        }
    }

    private String processFilter(Object val, Filter filter) {
        StringBuilder sb = new StringBuilder();

        String op = switch (filter.getOperator()) {
            case "greater" -> ">";
            case "less" -> "<";
            case "greater_equal" -> ">=";
            case "less_equal" -> "<=";
            default -> "=";
        };

        if (val instanceof String) {
            switch (filter.getType()) {
                case "date":
                    sb.append("DATE_FORMAT(").append(StringUtils.toUnderline(filter.getKey())).append(", \"%Y-%m-%d\")");
                    sb.append(String.format(" %s ", op)).append("date(").append("\"").append(val).append("\"").append(")");
                    break;
                default:
                    sb.append(StringUtils.toUnderline(filter.getKey()));
                    if (filter.isFuzzy()) {
                        sb.append(" like ").append("\"%").append(val).append("%\"");
                    } else {
                        sb.append(String.format(" %s ", op)).append("\"").append(val).append("\"");
                    }
            }
        } else {
            sb.append(StringUtils.toUnderline(filter.getKey()));
            if (filter.isFuzzy()) {
                sb.append(" like ").append("%").append(val).append("%");
            } else {
                sb.append(String.format(" %s ", op)).append(val);
            }
        }

        return sb.toString();
    }
}
