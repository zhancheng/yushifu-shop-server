package com.jemmy.framework.utils;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.ParameterizedType;
import java.util.Collection;
import java.util.Date;
import java.util.Map;

public class ClassUtils {

    public static <T> T def(T v, T d) {
        if (isExist(v)) {
            return v;
        }
        return d;
    }

    public static <T> Class<T> getGeneric(Class<?> clazz, int idx) {
        return (Class<T>) ((ParameterizedType) clazz.getGenericSuperclass()).getActualTypeArguments()[idx];
    }

    public static <T> T getBean(Class<?> clazz, int idx) {
        Class<T> c = getGeneric(clazz, idx);
        return SpringBeanUtils.getBean(c);
    }

    public static Boolean isBaseType(Class<?> c) {
        if (Date.class.isAssignableFrom(c)) {
            return true;
        }

        return c.getClassLoader() == null;
    }

    public static boolean isBlank(Object data) {
        if (data == null) {
            return true;
        }

        // 根据类型判空
        if (data instanceof String) return ((String) data).isBlank();
        if (data instanceof Collection) return ((Collection<?>) data).isEmpty();
        if (data instanceof Map) return ((Map<?, ?>) data).isEmpty();

        return false;
    }

    public static boolean isExist(Object data) {
        return !isBlank(data);
    }

    /**
     * 全部相符
     */
    @SafeVarargs
    public static <T> boolean equals(T target, T ...value) {
        if (isBlank(target)) {
            return false;
        }

        for (T item : value) {
            if (!target.equals(item)) {
                return false;
            }
        }

        return true;
    }

    /**
     * 任意一项相符即正确
     */
    @SafeVarargs
    public static <T> boolean arbitrarily(T target, T ...value) {
        if (isBlank(target)) {
            return false;
        }

        for (T item : value) {
            if (target.equals(item)) {
                return true;
            }
        }

        return false;
    }

    public static <T> T getFieldValue(final Field field, final Object t) throws Exception {
        Object val;
        try {
            String fieldName = field.getName();
            String methodName = "get" + Character.toUpperCase(fieldName.charAt(0)) + fieldName.substring(1);
            Method getterMethod = t.getClass().getMethod(methodName);
            val = getterMethod.invoke(t);
        } catch (NoSuchMethodException e) {
            val = field.get(t);
        }
        return (T) val;
    }
}
