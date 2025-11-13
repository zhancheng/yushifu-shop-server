package com.jemmy.framework.utils;

import com.alibaba.fastjson.JSON;

import java.lang.reflect.Field;
import java.lang.reflect.ParameterizedType;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class ListUtils {

    public static <T> List<T> concat(List<T> a, List<T> b) {
        Stream<T> res = Stream.concat(a.stream(), b.stream());

        return res.collect(Collectors.toList());
    }

    public static <T> List<T> concat(List<T> a, List<T> b, Boolean deduplication) {
        List<T> res = concat(a, b);

        if (deduplication) {
            return deduplication(res);
        }

        return res;
    }

    public static <T> List<T> deduplication(List<T> target) {
        return target.stream().distinct().collect(Collectors.toList());
    }

    public static <T> List<T> toEntity(List<?> target, Class<T> type) {
        return JSON.parseArray(JSON.toJSONString(target), type);
    }

    public static Class<?> getGenericType(Field field) {
        ParameterizedType stringListType = (ParameterizedType) field.getGenericType();
        return (Class<?>) stringListType.getActualTypeArguments()[0];
    }

    public static <T> List<T> of(T ...courses) {
        return new ArrayList<>(Arrays.asList(courses));
    }

    /**
     * 返回两个列表的交集（去重后），保持第一个列表中的元素顺序。
     *
     * @param <T>   元素类型
     * @param list1 第一个列表
     * @param list2 第二个列表
     * @return 包含在 list1 和 list2 中同时出现的元素列表
     */
    public static <T> List<T> intersection(List<? extends T> list1, List<? extends T> list2) {
        Objects.requireNonNull(list1, "list1 must not be null");
        Objects.requireNonNull(list2, "list2 must not be null");

        // 使用 HashSet 提高 contains 检查效率
        Set<T> set2 = new HashSet<>(list2);
        List<T> result = new ArrayList<>();

        for (T item : list1) {
            if (set2.contains(item) && !result.contains(item)) {
                result.add(item);
            }
        }
        return List.copyOf(result);
    }

    /**
     * 返回两个列表的多重交集，保留每个元素在两个列表中重复出现的最小次数
     *
     * @param <T>   元素类型
     * @param list1 第一个列表
     * @param list2 第二个列表
     * @return 交集列表，可包含重复元素
     */
    public static <T> List<T> multiIntersection(List<? extends T> list1, List<? extends T> list2) {
        Objects.requireNonNull(list1, "list1 must not be null");
        Objects.requireNonNull(list2, "list2 must not be null");

        // 统计 list2 中各元素的出现频次
        var freqMap = new java.util.HashMap<T, Integer>();
        for (T item : list2) {
            freqMap.merge(item, 1, Integer::sum);
        }

        List<T> result = new ArrayList<>();
        for (T item : list1) {
            var count = freqMap.getOrDefault(item, 0);
            if (count > 0) {
                result.add(item);
                freqMap.put(item, count - 1);
            }
        }
        return List.copyOf(result);
    }
}
