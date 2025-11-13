package com.jemmy.framework.interceptor;

import com.jemmy.framework.auto.api.WebFilterMethod;
import com.jemmy.framework.auto.api.annotation.ApiAnnotation;
import com.jemmy.framework.auto.api.annotation.WebFilter;
import com.jemmy.framework.auto.processor.FieldProcessor;
import com.jemmy.framework.auto.processor.ProcessorType;
import com.jemmy.framework.controller.EntityKey;
import com.jemmy.framework.utils.ClassUtils;
import com.jemmy.framework.utils.EntityUtils;
import com.jemmy.framework.utils.ListUtils;
import com.jemmy.framework.utils.StringUtils;
import com.jemmy.framework.utils.request.RequestUtils;
import com.jemmy.framework.utils.result.Result;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.core.MethodParameter;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.MediaType;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.lang.NonNull;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseBodyAdvice;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.*;

@ControllerAdvice
public class ResponseBodyAnalysis implements ResponseBodyAdvice<Object> {

    @Override
    public boolean supports(MethodParameter methodParameter, @NonNull Class aClass) {
        return methodParameter.hasMethodAnnotation(ApiAnnotation.class);
    }

    @Override
    public Object beforeBodyWrite(Object o, @NonNull MethodParameter methodParameter, @NonNull MediaType mediaType, @NonNull Class aClass, @NonNull ServerHttpRequest serverHttpRequest, @NonNull ServerHttpResponse serverHttpResponse) {
        HttpServletRequest request = RequestUtils.getServlet();

        Object aspect = request.getAttribute("aspect");

        if (o instanceof Result && ((Result<?>) o).getData() != null) {
            Object data = ((Result<?>) o).getData();

            String path = serverHttpRequest.getURI().getPath();

            Boolean isWebAPI = path.contains("WebAPI");
            Boolean isAdminAPI = path.contains("AdminAPI");

            if (List.class.isAssignableFrom(data.getClass()) && !((List<?>) data).isEmpty()) {
                data = ((List<?>) data).stream().map(v -> this.replace(path, v, new ArrayList<>(), isWebAPI, isAdminAPI, aspect, request)).toList();
            } else if (data instanceof Page && ((Page<?>) data).getSize() > 0) {
                data = new PageImpl<>(((Page<?>) data).getContent().stream().map(v -> this.replace(path, v, new ArrayList<>(), isWebAPI, isAdminAPI, aspect, request)).toList(), ((Page<?>) data).getPageable(), ((Page<?>) data).getTotalElements());
            } else if (!ClassUtils.isBaseType(data.getClass())) {
                data = this.replace(path, data, new ArrayList<>(), isWebAPI, isAdminAPI, aspect, request);
            }

            ((Result<Object>) o).setData(data);
        }

        if (aspect instanceof Aspect) {
            // 触发切面后置事件
            ((Aspect) aspect).after(o, serverHttpRequest, serverHttpResponse);
        }

        return o;
    }

    private Object replace(String path, Object entity, List<String> list, Boolean isWebAPI, Boolean isAdminAPI, Object aspect, HttpServletRequest request) {
        try {

            if (entity == null) {
                return null;
            }

            if (Map.class.isAssignableFrom(entity.getClass())) {
                return ((Map<?, ?>) entity).entrySet().stream().collect(HashMap::new, (m, v) -> m.put(v.getKey(), this.replace(path, v.getValue(), list, isWebAPI, isAdminAPI, aspect, request)), HashMap::putAll);
            }

            if (List.class.isAssignableFrom(entity.getClass())) {
                return ((List<?>) entity).stream().map(v -> this.replace(path, v, list, isWebAPI, isAdminAPI, aspect, request)).toList();
            }

            if (ClassUtils.isBaseType(entity.getClass())) {
                return entity;
            }

            Map<String, Object> res = new HashMap<>();

            for (Field field : EntityUtils.getFields(entity.getClass())) {

                Method method = null;

                try {
                    field.setAccessible(true);
                } catch (Exception e) {
                    continue;
                }

                try {
                    method = entity.getClass().getMethod("get" + StringUtils.upperCase(field.getName()));
                } catch (Exception ignored) {}

                String name = field.getName();

                if (field.isAnnotationPresent(WebFilter.class)) {

                    WebFilter webFilter = field.getAnnotation(WebFilter.class);

                    if (isWebAPI & (!(aspect instanceof AspectInterface) || ((AspectInterface) aspect).filter(request))) {
                        WebFilterMethod filterMethod = webFilter.filter();

                        if (filterMethod.equals(WebFilterMethod.UUID)) {

                            Class<?> type = field.getType();

                            if (List.class.isAssignableFrom(type) && EntityKey.class.isAssignableFrom(ListUtils.getGenericType(field))) {
                                List<EntityKey> l = (List<EntityKey>) field.get(entity);

                                if (l != null) {
                                    List<String> u = new ArrayList<>();

                                    for (EntityKey e : l) {
                                        u.add(e.getUuid());
                                    }

                                    res.put(name, u);

                                    continue;
                                }
                            } else if (EntityKey.class.isAssignableFrom(field.getType())) {
                                EntityKey e = (EntityKey) field.get(entity);

                                if (e != null) {
                                    res.put(name, e.getUuid());
                                    continue;
                                }
                            } else {
                                throw new RuntimeException(String.format("The %s field of the %s is not inherited from the EntityKey", field.getName(), entity.getClass().getName()));
                            }
                        } else if (filterMethod.equals(WebFilterMethod.TITLE)) {
                            res.put(name, EntityUtils.getTitleValue(field.get(entity)));
                            continue;
                        } else if (filterMethod.equals(WebFilterMethod.ALL) && ((webFilter.allows().length == 0 || Arrays.stream(webFilter.allows()).noneMatch(path::contains)) && (webFilter.block().length == 0 || Arrays.stream(webFilter.block()).anyMatch(path::contains)))) {
                            continue;
                        }
                    }
                }

                if (EntityKey.class.isAssignableFrom(field.getType()) && field.get(entity) != null) {
                    res.put(name, this.replace(path, field.get(entity), list, isWebAPI, isAdminAPI, aspect, request));
                    continue;
                }

                // 字段处理注解
                if (isAdminAPI && field.isAnnotationPresent(FieldProcessor.class)) {
                    FieldProcessor processor = field.getAnnotation(FieldProcessor.class);

                    // 价格字段处理
                    if (processor.type().equals(ProcessorType.PRICE)) {
                        Object price = field.get(entity);

                        if (price instanceof Double) {
                            // 分转元
                            res.put(name, (Double) price / 100);
                            continue;
                        }
                    }
                }

                if (List.class.isAssignableFrom(field.getType())) {
                    res.put(name, this.replace(path, field.get(entity), list, isWebAPI, isAdminAPI, aspect, request));
                    continue;
                }

                Object value = method != null ? method.invoke(entity) : field.get(entity);

                // 排除 null 值
                if (value != null) {
                    res.put(name, value);
                }
            }

            return res;
        } catch (IllegalAccessException | InvocationTargetException e) {
            throw new RuntimeException(e);
        }
    }
}
