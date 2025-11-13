package com.jemmy.framework.component.user;

import com.jemmy.framework.exception.AuthorityException;
import com.jemmy.framework.registrar.ControllerRegistrar;
import com.jemmy.framework.utils.StringUtils;
import com.jemmy.framework.utils.request.RequestUtils;
import com.jemmy.framework.utils.result.Result;
import jakarta.servlet.http.HttpServletRequest;

public class UserUtils {

    public static String getUserEntity() {
        return RequestUtils.getServlet().getHeader("Authorization-Entity");
    }

    public static com.jemmy.framework.user.User getUser() {
        return getUser(RequestUtils.getServlet(), com.jemmy.framework.user.User.class);
    }

    public static com.jemmy.framework.user.User getUser(HttpServletRequest request) {
        return getUser(request, false, com.jemmy.framework.user.User.class);
    }

    public static <U extends User> U getUser(Class<U> clazz) {
        return getUser(RequestUtils.getServlet(), clazz);
    }

    public static <U extends User> U getUser(HttpServletRequest request, Class<U> clazz) {
        return getUser(request, false, clazz);
    }

    public static <U extends User, C extends UserController<U, ?>> U getUser(HttpServletRequest request, Boolean isEmpty, Class<U> clazz) {
        String userId = request.getHeader("Authorization-ID");
        String userToken = request.getHeader("Authorization-Token");

        // 不存在请求头且不能为空时，返回权限异常
        if (StringUtils.isBlank(userId) || StringUtils.isBlank(userId) && !isEmpty) {
            throw new AuthorityException();
        }

        Result<U> result = ((C) ControllerRegistrar.get(clazz)).findByUuid(userId, userToken);

        if (result.isBlank()) {
            throw new AuthorityException();
        }

        return result.get();
    }

    public static String getUserId() {
        return getUserId(com.jemmy.framework.user.User.class);
    }

    public static <U extends User> String getUserId(Class<U> uClass) {
        return getUserId(RequestUtils.getServlet(), uClass);
    }

    public static <U extends User> String getUserId(HttpServletRequest request, Class<U> uClass) {
        return getUserId(request, false, uClass);
    }

    public static <U extends User, C extends UserController<U, ?>> String getUserId(HttpServletRequest request, Boolean isEmpty, Class<U> uClass) {
        String userId = request.getHeader("Authorization-ID");
        String userToken = request.getHeader("Authorization-Token");

        // 不存在请求头且不能为空时，返回权限异常
        if ((StringUtils.isBlank(userId) || StringUtils.isBlank(userId) && !isEmpty) || !((C) ControllerRegistrar.get(uClass)).existsByUuidAndToken(userId, userToken)) {
            throw new AuthorityException();
        }

        return userId;
    }
}
