package com.jemmy.framework.utils.config;

import com.jemmy.framework.auto.config.PrivateConfig;
import com.jemmy.framework.component.json.JemmyArray;
import com.jemmy.framework.component.json.JemmyJson;
import com.jemmy.framework.data.redis.Redis;
import com.jemmy.framework.utils.ClassUtils;
import com.jemmy.framework.utils.EntityUtils;
import com.jemmy.framework.utils.ListUtils;
import lombok.Getter;
import org.springframework.context.annotation.DependsOn;
import org.springframework.stereotype.Component;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;

@Component("Config")
@DependsOn("SpringBeanUtils")
public class Config<T> {

    private final static Redis<String> redisHash = new Redis<>("config");

    private String name;

    private Class<T> clazz;

    @Getter
    private JemmyJson content;

    @Getter
    private JemmyJson json;

    @Getter
    private T entity = null;

    public Config() {

    }

    public Config(Class<T> course) {
        name = course.getSimpleName();
        clazz = course;

        // 写入配置文件内容
        setContent();

        // 初始化
        initial();
    }

    /**
     * 初始化数据
     */
    private void initial() {
        // JSON 转 实体类
        setEntity();
    }

    private void setEntity() {
        JemmyJson json = new JemmyJson();

        T e;

        try {
            e = clazz.getConstructor().newInstance();
        } catch (InstantiationException | IllegalAccessException | InvocationTargetException | NoSuchMethodException err) {
            throw new RuntimeException(err);
        }

        for (Field field : EntityUtils.getFields(clazz)) {
            if (content.containsKey(field.getName())) {
                field.setAccessible(true);

                try {
                    Object value;

                    // 是否为数组类型
                    if (field.getType().getName().equals("java.util.List")) {
                        JemmyArray array = content.getJemmyArray(field.getName());
                        // 转换为 List 实体
                        value = array.toJavaList(ListUtils.getGenericType(field));
                    } else {
                        value = content.get(field.getName(), field.getType());
                    }

                    field.set(e, value);

                    // 是否存在私有配置注解
                    if (field.isAnnotationPresent(PrivateConfig.class)) {
                        continue;
                    }

                    json.put(field.getName(), value);
                } catch (IllegalAccessException illegalAccessException) {
                    illegalAccessException.printStackTrace();
                }

            }
        }

        this.json = json;
        entity = e;
    }

    public boolean set(JemmyJson json) {
        redisHash.put(name, BinaryUtils.stringToBinary(AesEncodeUtil.encrypt("ShConfigUtilsKey", JemmyJson.toJSONString(json))));

        // 写入配置文件内容
        content = json;

        // 写入配置文件后初始化属性
        initial();

        return true;
    }

    private void setContent() {
        try {
            String result = redisHash.get(name);
            result = ClassUtils.isExist(result) ? AesEncodeUtil.decrypt("ShConfigUtilsKey", BinaryUtils.toString(result)) : this.getDefContent();
            content = new JemmyJson(result);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private String getDefContent() throws NoSuchMethodException, IllegalAccessException, InvocationTargetException, InstantiationException {
        Object o = this.clazz.getConstructor().newInstance();
        JemmyJson json = new JemmyJson();

        for (Field field : EntityUtils.getFields(this.clazz)) {
            field.setAccessible(true);
            json.put(field.getName(), field.get(o));
        }

        return json.toJSONString();
    }
}