package com.jemmy.framework.utils.request;

import com.jemmy.framework.component.json.JemmyArray;
import com.jemmy.framework.component.json.JemmyJson;
import com.jemmy.framework.controller.EntityKey;
import com.jemmy.framework.controller.JpaController;
import com.jemmy.framework.exception.ResultException;
import com.jemmy.framework.registrar.ControllerRegistrar;
import com.jemmy.framework.utils.ClassUtils;

import java.util.List;

public class ParamParse {

    private final JemmyJson json;

    public ParamParse(JemmyJson json) {
        this.json = json;
    }

    public Integer getInteger(String key) {
        return getInteger(key, false);
    }

    public Integer getInteger(String key, boolean empty) {
        // 检查
        check(key, empty);

        return json.getInteger(key);
    }

    public String getString(String key) {
        return getString(key, false);
    }

    public String getStringAllowNull(String key) {
        return getString(key, true);
    }

    public String getString(String key, boolean empty) {
        // 检查
        check(key, empty);
        // 返回
        return json.getString(key);
    }

    public JemmyArray getArray(String key, boolean empty) {
        // 检查
        check(key, empty);
        // 返回
        return json.getJemmyArray(key);
    }

    public <T> List<T> getListAllowNull(String key, Class<T> clazz) {
        return getList(key, true, clazz);
    }

    public <T> List<T> getList(String key, Class<T> clazz) {
        return getList(key, false, clazz);
    }

    public <T> List<T> getList(String key, boolean empty, Class<T> clazz) {
        // 检查
        check(key, empty);

        return json.getJemmyArray(key).toJavaList(clazz);
    }

    public JemmyArray getArray(String key) {
        return getArray(key, false);
    }

    public JemmyJson getJson(String key, boolean empty) {
        // 检查
        check(key, empty);
        // 返回
        return json.getJemmyJson(key);
    }

    public JemmyJson getJson(String key) {
        return getJson(key, false);
    }

    public <T> T getJavaObjcet(String key, Class<T> clazz) {
        return getJavaObjcet(key, clazz, false);
    }

    public <T> T getJavaObjcet(String key, Class<T> clazz, boolean empty) {
        // 检查
        check(key, empty);
        // 返回
        return json.get(key, clazz);
    }

    public <T extends EntityKey> T getEntity(String key, Class<T> entity) {
        return getEntity(key, entity, false);
    }

    public <T extends EntityKey> T getEntity(String key, Class<T> entity, boolean empty) {
        // 检查
        check(key, empty);

        JpaController<T, ?> controller = ControllerRegistrar.get(entity);
        Object value = json.get(key);

        if (value instanceof String) {
            return controller.controller.findByUuid((String) value).get();
        }

        return json.get(key, entity);
    }

    /**
     * 检查
     * @param key Key
     * @param empty 可否为空值
     */
    private void check(String key, boolean empty) {
        // 可以为空时，不检查
        if (empty) {
            return;
        }

        // Key 为空或者 Value 为空时抛出 ResultException
        if (!json.containsKey(key) || ClassUtils.isBlank(json.get(key))) {
            throw new ResultException(String.format("Parameter %s is required", key));
        }
    }

    public boolean containsKey(String key) {
        return json.containsKey(key);
    }
}
