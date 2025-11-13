package com.jemmy.framework.auto.param;

import com.jemmy.framework.admin.controller.TokenController;
import com.jemmy.framework.annotation.FieldAttr;
import com.jemmy.framework.component.json.JemmyArray;
import com.jemmy.framework.component.json.JemmyJson;
import com.jemmy.framework.component.password.Password;
import com.jemmy.framework.component.user.User;
import com.jemmy.framework.controller.EntityKey;
import com.jemmy.framework.controller.JpaController;
import com.jemmy.framework.exception.ResultException;
import com.jemmy.framework.registrar.ControllerRegistrar;
import com.jemmy.framework.utils.*;
import com.jemmy.framework.utils.request.CookieUtils;
import com.jemmy.framework.utils.request.RequestParamUtils;
import com.jemmy.framework.utils.request.RequestUtils;
import com.jemmy.framework.utils.result.Result;
import org.springframework.core.MethodParameter;
import org.springframework.lang.NonNull;
import org.springframework.web.bind.support.WebDataBinderFactory;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.method.support.ModelAndViewContainer;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.ParameterizedType;
import java.time.LocalTime;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

public class ParamController implements HandlerMethodArgumentResolver {

    private final TokenController tokenController = SpringBeanUtils.getBean(TokenController.class);

    public boolean supportsParameter(MethodParameter parameter) {
        return parameter.hasParameterAnnotation(AutoParam.class);
    }

    public Object resolveArgument(MethodParameter methodParameter, ModelAndViewContainer modelAndViewContainer, @NonNull NativeWebRequest nativeWebRequest, WebDataBinderFactory webDataBinderFactory) throws InvocationTargetException, NoSuchMethodException, InstantiationException, IllegalAccessException, ResultException {
        AutoParam autoParam = methodParameter.getParameterAnnotation(AutoParam.class);

        if (autoParam != null) {

            // 参数类型
            Class<?> type = methodParameter.getParameterType();

            // 获取参数
            JemmyJson params = switch (autoParam.method()) {
                case COOKIE -> RequestParamUtils.getCookieParams();
                case HEADER -> RequestParamUtils.getHeaderParams();
                default -> RequestParamUtils.getWrapperParams();
            };

            // 参数名称
            String name = methodParameter.getParameterName();

            Object value = null;

            switch (autoParam.type()) {
                case AUTO:
                    value = autoMethod(autoParam, methodParameter, type, params, name);
                    break;
                case JSON:
                    value = params;
                    break;
                case PARAM:
                    Object param = params.get(StringUtils.defaults(autoParam.value(), methodParameter.getParameterName()));

                    // 最后根据参数名返回参数值
                    if (autoParam.required() && param == null) {
                        throw new ResultException(name + " is required");
                    }

                    value = Converter.cast(param == null ? StringUtils.isBlank(autoParam.defaults()) ? null : autoParam.defaults() : param, type);
                    break;
                case ID_TO_ENTITY:
                    // 首先判断是否为 ID 转 实体
                    if (params.containsKey(name + "_id")) {
                        value = idToEntity(type, params.getString(name + "_id"), autoParam.required());
                        break;
                    }

                    if (params.containsKey(name) && params.get(name) instanceof String) {
                        value = idToEntity(type, params.getString(name), autoParam.required());
                        break;
                    }

                    // 是否允许为空，为空返回 null
                    if (autoParam.required()) {
                        // 返回异常信息
                        throw new ResultException(String.format("%s is required", name));
                    }

                    break;
                case PARAM_TO_ENTITY:
                    value = params.toJavaObject(type);
                    break;
            }

            // 触发参数校验
            if (!autoParam.verify().equals(ParamVerify.class)) {
                autoParam.verify().getConstructor().newInstance().after(value, RequestUtils.getServlet());
            }

            return value;
        }

        return null;
    }

    private Object autoMethod(AutoParam autoParam, MethodParameter methodParameter, Class<?> type, JemmyJson params, String name) throws InvocationTargetException, NoSuchMethodException, InstantiationException, ResultException, IllegalAccessException {
        // 是否为实体类
        if (EntityKey.class.isAssignableFrom(type)) {
            // 是否开启了账号转换
            if (autoParam.account() && User.class.isAssignableFrom(type)) {
                return getVerifyData(type);
            }
            // 首先判断是否为 ID 转 实体
            if (params.containsKey(name + "_id")) {
                return idToEntity(type, params.getString(name + "_id"), autoParam.required());
            } else if (params.containsKey(name) && ClassUtils.isExist(params.get(name)) && params.get(name) instanceof String) {
                return idToEntity(type, params.getString(name), autoParam.required());
            } else {
                // 参数 转 实体类
                var entity = paramToEntity(type, params);

                if (entity == null && ClassUtils.isExist(autoParam.defaults())) {
                    return JemmyJson.toJavaObject(autoParam.defaults(), type);
                }

                if (entity == null && autoParam.required()) {
                    throw new ResultException(name + " is required");
                }

                return entity;
            }
        }

        // 类型为枚举类型时
        else if (type.isEnum()) {
            Object param = params.get(name);

            // 当参数为空
            if (param == null) {
                // 是否为必须值
                if (autoParam.required()) {
                    // 返回异常信息
                    throw new ResultException(String.format("%s is required", name));
                }

                // 返回空值
                return null;
            }

            Enum<?> e = (Enum<?>) Arrays.stream(type.getEnumConstants()).filter(v -> ((Enum<?>) v).name().equals(param)).findAny().orElse(null);

            if (e != null) {
                return e;
            }

            // 没有匹配值，判断是否为必须值
            if (autoParam.required()) {
                throw new ResultException(name + " has no matching value");
            }

            // 返回空值
            return null;
        }

        // 是否为 JSON 参数类型
        else if (type.equals(JemmyJson.class)) {
            if (params.containsKey(name)) {
                return params.getJemmyJson(name);
            }

            if (autoParam.required()) {
                throw new ResultException(name + " is required");
            }

            return null;
        }

        // 是否为 ARRAY 参数类型
        else if (type.equals(JemmyArray.class)) {
            if (params.containsKey(name)) {
                return params.getJemmyArray(name);
            }

            if (autoParam.required()) {
                throw new ResultException(name + " is required");
            }

            return null;
        }

        else if (type.isAssignableFrom(Date.class)) {
            Object param = params.get(name);

            if (!checkRequired(name, param, autoParam)) {
                // 返回空值
                return null;
            }

            if (param instanceof String) {
                return DateUtils.parse((String) param);
            }

            return null;
        }

        String key = StringUtils.defaults(autoParam.value(), methodParameter.getParameterName());

        if (List.class.isAssignableFrom(type)) {
            ParameterizedType t = (ParameterizedType) methodParameter.getGenericParameterType();

            JemmyArray array = params.getJemmyArray(key);

            if (array == null || array.size() <= 0) {
                if (autoParam.required()) {
                    throw new ResultException(name + " is required");
                } else {
                    return null;
                }
            }

            // 获取 List 类型
            Class<?> clazz = (Class<?>) t.getActualTypeArguments()[0];

            // 是否为实体类型
            if (EntityKey.class.isAssignableFrom(clazz)) {

                JemmyArray entityArray = new JemmyArray();

                // 获取控制器
                JpaController<EntityKey, ?> controller = ((EntityKey) clazz.getConstructor().newInstance()).getController();

                // 循环遍历参数
                for (Object obj : array) {

                    // 数组值为字符串类型，查找 uuid
                    if (obj instanceof String) {
                        Result<?> result = controller.controller.findByUuid((String) obj);

                        if (!result.isNormal()) {
                            throw new ResultException(name + " does not exist");
                        }

                        entityArray.add(result.getData());
                    } else {
                        entityArray.add(obj);
                    }
                }

                array = entityArray;
            }

            return array.toJavaList(t);
        }

        // 判断是否非基础类型，尝试将参数合并到对象
        if (!ClassUtils.isBaseType(type)) {
            Object obj = type.getConstructor().newInstance();
            // 是否初始化
            boolean init = false;

            for (Field field : EntityUtils.getFields(obj.getClass())) {
                if (params.containsKey(field.getName())) {
                    field.setAccessible(true);
                    try {
                        field.set(obj, params.get(field.getName(), field.getType()));
                    } catch (IllegalAccessException e) {
                        throw new RuntimeException(e);
                    }
                    init = true;
                }
            }

            // 已初始化，返回对象
            if (init) {
                return obj;
            }
        }

        Object param = params.get(key);
        if (param == null) param = params.get(key.toLowerCase());

        // 最后根据参数名返回参数值
        if (param == null && autoParam.required()) {
            throw new ResultException(name + " is required");
        }

        // 赋予默认值
        Object value = param == null ? StringUtils.isBlank(autoParam.defaults()) ? null : autoParam.defaults() : param;

        // 参数类型不为 Object 时，进行类型转换
        if (!type.getSimpleName().equals("Object")) {
            value = Converter.cast(value, type);
        }

        if (autoParam.matching().length > 0) {
            this.verifyValue(name, autoParam.matching(), value);
        }

        return value;
    }

    private Object getVerifyData(Class<?> clazz) {
        String id = RequestParamUtils.getHeaderParam("Authorization-ID");
        String token = RequestParamUtils.getHeaderParam("Authorization-Token");

        // 校验
        if (!tokenController.getStatus(token, clazz.getSimpleName().toUpperCase() + "_ACCOUNTS_TOKEN", id)) {
            throw new ResultException(Result.HTTP403());
        }

        // 获取控制器
        JpaController<?, ?> controller = ControllerRegistrar.get(clazz);

        // 根据 UUID 获取数据
        return controller.controller.findByUuid(id).get();
    }

    private Object paramToEntity(Class<?> type, JemmyJson params) throws IllegalAccessException, NoSuchMethodException, InvocationTargetException, InstantiationException, ResultException {
        Object entity = type.getConstructor().newInstance();
        // 判断是否初始化
        boolean init = false;

        for (Field field : EntityUtils.getFields(entity.getClass())) {
            FieldAttr fieldAttr = field.getAnnotation(FieldAttr.class);

            // 对私有字段的访问取消权限检查
            field.setAccessible(true);

            if (EntityKey.class.isAssignableFrom(field.getType())) {
                // 属性值
                String param = null;
                // 属性名
                String key = null;

                if (fieldAttr != null) {
                    if (!fieldAttr.cookie().isBlank()) {
                        param = CookieUtils.get(RequestUtils.getServlet(), fieldAttr.cookie());
                        key = fieldAttr.cookie() + " cookie";
                    } else if (!StringUtils.isBlank(fieldAttr.key())){
                        param = fieldAttr.key();
                        key = field.getName();
                    }
                }

                if (param == null && params.containsKey(field.getName())) {
                    Object p = params.get(field.getName());

                    if (p instanceof String) {
                        param = params.get(field.getName());
                        key = field.getName();
                    } else {
                        field.set(entity, params.get(field.getName(), field.getType()));
                        init = true;
                        continue;
                    }
                }

                if (param == null && params.get(field.getName()) instanceof String) {
                    param = params.get(field.getName());
                    key = field.getName();
                }

                if (param == null) {
                    param = params.get(field.getName() + "_id");
                    key = field.getName() + "_id";
                }

                // 属性值为空时跳过
                if (StringUtils.isBlank(param)) {
                    continue;
                }

                // 到这步证明存在对应属性
                init = true;

                Result<?> result = ((EntityKey) field.getType().getConstructor().newInstance()).getController().controller.findByUuid(param);

                if (result.isBlank()) {
                    // 密码实体类时值为字符串且不是UUID，新建为密码实体
                    if (Password.class.isAssignableFrom(field.getType())) {
                        field.set(entity, Password.create(param));
                    } else {
                        throw new ResultException(field.getName() + " does not exist");
                    }
                } else {
                    field.set(entity, result.getData());
                }
            } else {
                if (List.class.isAssignableFrom(field.getType())) {
                    JemmyArray list = params.getJemmyArray(field.getName());

                    if (list == null) {
                        field.set(entity, null);
                    } else {
                        Class<?> clazz = ListUtils.getGenericType(field);

                        if (EntityKey.class.isAssignableFrom(clazz)) {
                            for (int i = 0; i < list.size(); i++) {
                                Object v = list.get(i);

                                if (v == null) {
                                    continue;
                                }

                                if (v instanceof String) {
                                    Result<?> result = ((EntityKey) clazz.getConstructor().newInstance()).getController().controller.findByUuid((String) v);

                                    if (result.isBlank()) {
                                        throw new ResultException(field.getName() + " does not exist");
                                    }

                                    list.set(i, result.getData());
                                } else {
                                    list.set(i, paramToEntity(clazz, list.getJemmyJson(i)));
                                }
                            }
                        } else if (clazz.isEnum()) {
                            for (int i = 0; i < list.size(); i++) {
                                Object v = list.get(i);

                                if (v == null) {
                                    continue;
                                }

                                if (clazz.isAssignableFrom(v.getClass())) {
                                    list.set(i, v);
                                } else if (v instanceof String) {
                                    Enum<?> e = (Enum<?>) Arrays.stream(field.getType().getEnumConstants()).filter(f -> ((Enum<?>) f).name().equals(v)).findAny().orElse(null);

                                    if (e == null) {
                                        throw new ResultException(field.getName() + " does not exist");
                                    }

                                    list.set(i, e);
                                }
                           }
                        } else {
                            for (int i = 0; i < list.size(); i++) {
                                Object item = list.get(i);

                                if (ClassUtils.isBaseType(item.getClass())) {
                                    list.set(i, item);
                                } else {
                                    JemmyJson v = list.getJemmyJson(i);
                                    list.set(i, paramToEntity(clazz, v));
                                }
                            }
                        }

                        field.set(entity, list.toJavaList(clazz));
                        // 已初始化
                        init = true;
                    }
                }

                // 类型为枚举类型时
                else if (field.getType().isEnum()) {
                    Object param = params.get(field.getName());

                    // 当参数为空
                    if (param == null) {
                        // 是否为必须值
                        if (fieldAttr.required()) {
                            // 返回异常信息
                            throw new ResultException(String.format("%s is required", field.getName()));
                        }

                        // 跳过
                        continue;
                    }

                    Enum<?> e = (Enum<?>) Arrays.stream(field.getType().getEnumConstants()).filter(v -> ((Enum<?>) v).name().equals(param)).findAny().orElse(null);

                    if (e != null) {
                        field.set(entity, e);
                    }

                    // 没有匹配值，判断是否为必须值
                    else if (fieldAttr != null && fieldAttr.required()) {
                        throw new ResultException(field.getName() + " has no matching value");
                    }

                    // 已初始化
                    init = true;
                }

                else if (params.containsKey(field.getName())) {
                    Object v = params.get(field.getName());

                    if (v instanceof String && Date.class.isAssignableFrom(field.getType()) && StringUtils.isExist((String) v)) {
                        field.set(entity, DateUtils.parse((String) v));
                    } else if (v instanceof String && LocalTime.class.isAssignableFrom(field.getType()) && StringUtils.isExist((String) v)) {
                        field.set(entity, LocalTime.parse((String) v));
                    } else {
                        field.set(entity, params.get(field.getName(), field.getType()));
                    }

                    // 已初始化
                    init = true;
                }
            }
        }

        if (!init) {
            return null;
        }

        return entity;
    }

    private Object idToEntity(Class<?> type, String id, Boolean required) throws NoSuchMethodException, IllegalAccessException, InvocationTargetException, InstantiationException, ResultException {
        if (StringUtils.isBlank(id)) {
            if (!required) {
                return null;
            }

            throw new ResultException(type.getSimpleName() + "_id is required");
        }

        JpaController<?, ?> controller = ((EntityKey) type.getConstructor().newInstance()).getController();

        Result<?> result = controller.controller.findByUuid(id);

        if (result.isNormal()) {
            return result.getData();
        }

        throw new ResultException(type.getSimpleName() + "_id corresponding data does not exist");
    }

    /**
     * 校验属性值
     */
    private void verifyValue(String name, String[] verify, Object value) throws ResultException {

        boolean err = false;

        if (value instanceof Integer) {
            boolean exist = false;
            for (String s : verify) {
                // 判断是否包含
                if (Integer.valueOf(s).equals(value)) {
                    exist = true;
                    break;
                }
            }
            err = !exist;
        } else if (value instanceof String) {
            err = !Arrays.asList(verify).contains(value);
        }

        // 存在参数错误时抛出异常，返回前端
        if (err) {
            throw new ResultException(String.format("'%s' parameter is invalid", name));
        }
    }

    private boolean checkRequired(String name, Object param, AutoParam autoParam) {
        // 当参数为空
        if (ClassUtils.isBlank(param)) {
            // 是否为必须值
            if (autoParam.required()) {
                // 返回异常信息
                throw new ResultException(String.format("%s is required", name));
            }
            return false;
        }
        return true;
    }
}
