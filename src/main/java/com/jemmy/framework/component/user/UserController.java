package com.jemmy.framework.component.user;

import com.jemmy.config.RequestPath;
import com.jemmy.framework.admin.controller.TokenController;
import com.jemmy.framework.admin.dao.Token;
import com.jemmy.framework.auto.api.Authority;
import com.jemmy.framework.auto.api.annotation.Delete;
import com.jemmy.framework.auto.api.annotation.Get;
import com.jemmy.framework.auto.api.annotation.Post;
import com.jemmy.framework.auto.param.AutoParam;
import com.jemmy.framework.auto.param.AutoParamType;
import com.jemmy.framework.auto.param.ParamMethod;
import com.jemmy.framework.component.access.AccessController;
import com.jemmy.framework.component.domain.HostAuthority;
import com.jemmy.framework.component.increase.Increase;
import com.jemmy.framework.component.increase.IncreaseController;
import com.jemmy.framework.component.json.JemmyArray;
import com.jemmy.framework.component.json.JemmyJson;
import com.jemmy.framework.component.order.OrderStatisticsController;
import com.jemmy.framework.component.password.PasswordController;
import com.jemmy.framework.component.promote.PromoteController;
import com.jemmy.framework.component.resources.image.ImageController;
import com.jemmy.framework.component.resources.image.ResourceImage;
import com.jemmy.framework.component.user.authorization.Authorization;
import com.jemmy.framework.component.user.authorization.AuthorizationController;
import com.jemmy.framework.component.user.point.UserPointController;
import com.jemmy.framework.component.validate_code.ValidateCodeController;
import com.jemmy.framework.component.weixin.WxUtils;
import com.jemmy.framework.component.weixin.login.WxLoginController;
import com.jemmy.framework.controller.JpaController;
import com.jemmy.framework.exception.ResultException;
import com.jemmy.framework.utils.*;
import com.jemmy.framework.utils.file.ClassPathResourceReader;
import com.jemmy.framework.utils.request.IpUtil;
import com.jemmy.framework.utils.request.ParamParse;
import com.jemmy.framework.utils.result.Result;
import com.jemmy.framework.utils.result.ResultCode;
import jakarta.servlet.http.HttpServletRequest;
import org.apache.commons.io.FileUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

import java.io.File;
import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.nio.charset.StandardCharsets;
import java.util.*;

public class UserController<U extends User, R extends UserRepository<U>> extends JpaController<U, R> implements UserEvent<U>  {

    private final String prefix;

    private final LockMap<String> keyLock = LockMap.forLargeKeySet();

    private final WxLoginController wxLoginController = SpringBeanUtils.getBean(WxLoginController.class);

    private final ImageController imageController = SpringBeanUtils.getBean(ImageController.class);

    private final AccessController accessController = SpringBeanUtils.getBean(AccessController.class);

    private final OrderStatisticsController orderStatisticsController = SpringBeanUtils.getBean(OrderStatisticsController.class);

    private final PromoteController promoteController = SpringBeanUtils.getBean(PromoteController.class);

    private final TokenController tokenController = SpringBeanUtils.getBean(TokenController.class);

    private final IncreaseController increaseController = SpringBeanUtils.getBean(IncreaseController.class);

    private final ValidateCodeController validateCodeController = SpringBeanUtils.getBean(ValidateCodeController.class);

    private final PasswordController passwordController = SpringBeanUtils.getBean(PasswordController.class);

    private final AuthorizationController authorizationController = SpringBeanUtils.getBean(AuthorizationController.class);

    private static JemmyArray menuConfig = null;

    private final String ENTITY_NAME;

    public UserController(String prefix) {
        this.prefix = prefix;
        this.ENTITY_NAME = getEntity().getSimpleName().toUpperCase();

        UserRegistrar.add(getEntity().getSimpleName(), this);
    }

    @Post(path = RequestPath.ADMIN)
    public Result<?> findAllToPage(@AutoParam Integer page, @AutoParam(required = false, defaults = "10") Integer size, @AutoParam(required = false) String search) throws InvocationTargetException, NoSuchMethodException, InstantiationException, IllegalAccessException {

        List<JemmyJson> res = new ArrayList<>();

        Page<U> userPage;

        // 是否存在搜索条件
        if (StringUtils.isExist(search)) {
            Result<Page<U>> result = controller.searchToPage(page, size, search);

            if (result.isBlank()) {
                return result;
            }

            userPage = result.getData();
        } else {

            userPage = repository.findAllByLogin(true, PageRequest.of(page, size, Sort.Direction.DESC, "createdDate"));
        }

        for (User user : userPage) {
            JemmyJson json = new JemmyJson(user);

            json.put("accessFrequency", accessController.getCountByUser(user));
            json.put("orderTotal", orderStatisticsController.getTotalAmountByUser(user));
            json.put("lastAccess", accessController.getLastAccessDateByUser(user));

            // TODO 根据用户去统计
//            json.put("totalCommission", promoteController.getTotalCommission(user));

            res.add(json);
        }

        return Result.HTTP200()
                .setData(new ListPage<>(res, PageRequest.of(page, size, Sort.Direction.DESC, "createdDate"), userPage.getTotalElements()));
    }

    @Post(path = RequestPath.ADMIN)
    public Result<?> changeDisable(@AutoParam U user, @AutoParam Boolean disable) {
        if (disable && !user.getStatus().equals(1)) {
            return Result.code("NOT_ALLOWED");
        }

        if (disable && user.getStatus().equals(3)) {
            return Result.HTTP200();
        }

        user.setStatus(disable ? 3 : 1);

        return save(user).toEmpty();
    }

    @Get
    public Result<U> findByUuid(@AutoParam String i, @AutoParam(method = ParamMethod.HEADER, value = "Authorization-Token") String token) {
        if (!tokenController.getStatus(token, String.format("%s_ACCOUNTS_TOKEN", getEntity().getSimpleName().toUpperCase()), i)) {
            return Result.HTTP403();
        }

        U user = repository.findByUuid(i);

        if (user == null) {
            return Result.HTTP403();
        }

        return Result.HTTP200(user);
    }

    public Result<U> findByUuid(String i) {
        return controller.examineFind(repository.findByUuid(i));
    }

    public String updateToken(U user) {
        return tokenController.getTokenStr(String.format("%s_ACCOUNTS_TOKEN", getEntity().getSimpleName().toUpperCase()), user.getUuid(), TokenController.SEVEN_DAY_PERIOD);
    }

    @Get
    public Result<List<U>> search(@AutoParam String search) {
        return controller.search(search);
    }

    /**
     * 根据公众号 openid 登陆或注册
     */
    @Get
    public Result<Map<String, Object>> loginByMpOpenid(@AutoParam String code) throws NoSuchMethodException, InvocationTargetException, InstantiationException, IllegalAccessException {
        Result<JemmyJson> res = wxLoginController.mpLogin(code);

        String openid = res.get().getString("openid");

        U u = findByAuthorization("mp_openid", openid);

        if (u != null) {
            return Result.<Map<String, Object>>of(ResultCode.HTTP200).setData(this.setToken(u));
        }

        U user = entity.getConstructor().newInstance();

        user.setUsername("微信用户");
        user.setLogin(true);
        user.setIp(IpUtil.getIpAddr());
        user.addAuthorization(Authorization.create(ENTITY_NAME, "mp_openid", openid));
        // Set uid
        this.setUid(user);

        return Result.HTTP200(setToken(user));
    }

    @Get
    public Result<Map<String, Object>> loginOrCreate(@AutoParam(required = false) String weOpenid, @AutoParam(required = false) String mpOpenid, @AutoParam(required = false) String ttOpenid, HttpServletRequest request) throws NoSuchMethodException, InstantiationException, IllegalAccessException, InvocationTargetException {
        try {
            keyLock.lock(this.getClass().getName() + "-LoginOrCreate");

            U user = entity.getConstructor().newInstance();

            if (StringUtils.isExist(weOpenid)) {
                U u = findByAuthorization("we_openid", weOpenid);

                if (u != null) {
                    return Result.<Map<String, Object>>of(ResultCode.HTTP200).setData(this.setToken(u));
                }

                user.addAuthorization(Authorization.create(ENTITY_NAME, "we_openid", weOpenid));
            } else if (StringUtils.isExist(ttOpenid)) {
                U u = findByAuthorization("tt_openid", ttOpenid);

                if (u != null) {
                    return Result.<Map<String, Object>>of(ResultCode.HTTP200).setData(this.setToken(u));
                }

                user.addAuthorization(Authorization.create(ENTITY_NAME, "tt_openid", ttOpenid));
            } else if (StringUtils.isExist(mpOpenid)) {
                U u = findByAuthorization("mp_openid", mpOpenid);

                if (u != null) {
                    return Result.<Map<String, Object>>of(ResultCode.HTTP200).setData(this.setToken(u));
                }

                user.addAuthorization(Authorization.create(ENTITY_NAME, "mp_openid", mpOpenid));
            }

            user.setIp(IpUtil.getIpAddr(request));
            // Set uid
            this.setUid(user);
            // 保存并写入token
            return Result.HTTP200(this.setToken(user));
        } catch (InterruptedException e) {
            return new Result<>(ResultCode.HTTP500).setMessage("线程锁异常").putMessage(e.getMessage()).toObject();
        } finally {
            keyLock.unlock(this.getClass().getName() + "-LoginOrCreate");
        }
    }

    @Get
    public Result<Map<String, Object>> fastLogin(@AutoParam(required = false) String weOpenid, @AutoParam(required = false) String mpOpenid, @AutoParam(required = false) String ttOpenid, HttpServletRequest request) throws NoSuchMethodException, InstantiationException, IllegalAccessException, InvocationTargetException {
        try {
            keyLock.lock(this.getClass().getName() + "-Login");

            U user = entity.getConstructor().newInstance();

            if (StringUtils.isExist(weOpenid)) {
                U u = findByAuthorization("we_openid", weOpenid);

                if (u != null) {
                    u.setLogin(true);
                    return Result.<Map<String, Object>>of(ResultCode.HTTP200).setData(this.setToken(u));
                }

                user.addAuthorization(Authorization.create(ENTITY_NAME, "we_openid", weOpenid));
            } else if (StringUtils.isExist(ttOpenid)) {
                U u = findByAuthorization("tt_openid", ttOpenid);

                if (u != null) {
                    u.setLogin(true);
                    return Result.<Map<String, Object>>of(ResultCode.HTTP200).setData(this.setToken(u));
                }

                user.addAuthorization(Authorization.create(ENTITY_NAME, "tt_openid", ttOpenid));
            } else if (StringUtils.isExist(mpOpenid)) {
                U u = findByAuthorization("mp_openid", mpOpenid);

                if (u != null) {
                    u.setLogin(true);
                    return Result.<Map<String, Object>>of(ResultCode.HTTP200).setData(this.setToken(u));
                }

                user.addAuthorization(Authorization.create(ENTITY_NAME, "mp_openid", mpOpenid));
            }

            user.setLogin(true);
            user.setIp(IpUtil.getIpAddr(request));
            // Set uid
            this.setUid(user);
            // 保存并写入token
            return Result.HTTP200(this.setToken(user));
        } catch (InterruptedException e) {
            return new Result<>(ResultCode.HTTP500).setMessage("线程锁异常").putMessage(e.getMessage()).toObject();
        } finally {
            keyLock.unlock(this.getClass().getName() + "-Login");
        }
    }

    @Get
    public Result<Map<String, Object>> create(HttpServletRequest request) throws NoSuchMethodException, InstantiationException, IllegalAccessException, InvocationTargetException {
        try {
            keyLock.lock(this.getClass().getName() + "-Create");

            U user = entity.getConstructor().newInstance();

            user.setIp(IpUtil.getIpAddr(request));
            // Set uid
            this.setUid(user);
            // 保存并写入token
            return Result.HTTP200(this.setToken(user));
        } catch (InterruptedException e) {
            return new Result<>(ResultCode.HTTP500).setMessage("线程锁异常").putMessage(e.getMessage()).toObject();
        } finally {
            keyLock.unlock(this.getClass().getName() + "-Create");
        }
    }

    /**
     * 设置 Token
     *
     * @param user 用户实体
     */
    private Map<String, Object> setToken(U user) {
        user.save();

        Map<String, Object> res = new HashMap<>();

        String token = this.updateToken(user);

        res.put("token", token);
        res.put("user", user);

        return res;
    }

    @Post
    public Result<U> updateAnonymous(@AutoParam(type = AutoParamType.JSON) JemmyJson param, @AutoParam U user) throws Exception {
        Result<ResourceImage> result = imageController.upload(param.getString("avatarUrl"));

        if (result.isBlank()) {
            return result.toObject();
        }

        user.setAvatar(result.getData());
        user.setUsername(param.getString("nickName"));
        user.setCountry(param.getString("country"));
        user.setProvince(param.getString("province"));
        user.setCity(param.getString("city"));
        user.setLogin(true);

        user.addAuthorization(Authorization.create(ENTITY_NAME, "we_openid", param.getString("weOpenid")));

        return controller.callbackSave(user);
    }

    @Post
    public Result<U> bindPhoneNumber(@AutoParam String phone, @AutoParam String code, @AutoParam U user) {
        if (StringUtils.isExist(user.getPhone())) {
            return Result.<U>of(ResultCode.HTTP409)
                    .setMessage("The current account is bound to a number")
                    .setCode("BOUND");
        }

        U u = repository.findByPhone(phone);

        if (u != null) {
            return Result.<U>of(ResultCode.HTTP409)
                    .setMessage("The current number bound account is " + u.getUsername())
                    .setCode("BE_BOUND")
                    .setInfo(u.getUsername());
        }

        user.setPhone(phone);
        user.setCode(code);

        return controller.callbackSave(user);
    }

    @Post
    public Result<User> loginByPhoneNumber(@AutoParam String phone, @AutoParam String user_id) {
        User u = repository.findByPhone(phone);

        if (u == null) {
            return Result.of(ResultCode.HTTP404);
        }

        // 删除当前匿名用户
        controller.deleteByUuid(user_id);

        return Result.<User>of(ResultCode.HTTP200).setData(u);
    }

    @Post("登录或注册")
    public Result<User> loginOrByPhoneNumber(@AutoParam String phone, @AutoParam String user_id) {
        User u = repository.findByPhone(phone);

        if (u == null) {
            return Result.of(ResultCode.HTTP404);
        }

        // 删除当前匿名用户
        controller.deleteByUuid(user_id);

        return Result.<User>of(ResultCode.HTTP200).setData(u);
    }

    @Delete(path = RequestPath.ADMIN)
    public Result<?> delete(@AutoParam U user) {
        return controller.delete(user.getUuid());
    }

    @Get(authority = Authority.ROOT)
    public Result<?> updateAvatar() {
        List<U> users = repository.findAll();

        for (U user : users) {
            if (user.getAvatar() == null && user.getAvatarUrl() != null) {
                try {
                    var status = imageController.upload(user.getAvatarUrl());
                    user.setAvatar(status.getData());
                    save(user);
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            }
        }

        return Result.HTTP200();
    }

    public Boolean existsByUuidAndToken(String uuid, String token) {
        return tokenController.getStatus(token, String.format("%s_ACCOUNTS_TOKEN", getEntity().getSimpleName().toUpperCase()), uuid);
    }

    @Get(path = RequestPath.ADMIN)
    public Result<JemmyArray> getMenu() throws IOException {

        if (menuConfig != null) {
            return Result.HTTP200(menuConfig);
        }

        File file = ClassPathResourceReader.getFile("static/admin/config/user_menu.json");
        // 如果文件不存在，返回 404 即可
        if (file == null || !file.exists()) {
            return Result.HTTP404();
        }
        // 文件转 JSON
        menuConfig = JemmyArray.toJemmyArray(FileUtils.readFileToString(file, StandardCharsets.UTF_8));

        return Result.HTTP200(menuConfig);
    }

    @Post
    public Result<?> updateAvatarAndUsername(@AutoParam ResourceImage avatar, @AutoParam String username) {
        U user = UserUtils.getUser(entity);

        WxUtils.checkString(username, user.getAuthorizationValue("we_openid"));

        if (avatar != null) {
            WxUtils.checkImage(avatar, user.getAuthorizationValue("we_openid"));
        }

        user.setAvatar(avatar);
        user.setUsername(username);

        return controller.save(user).toEmpty();
    }

    /**
     * 获取二维码登录校验的 Token
     */
    @Get(hostAuthority = HostAuthority.HostAuthorityEnum.CODE_LOGIN)
    public Result<String> getLoginToken() {
        return Result.HTTP200(tokenController.getTokenStr("CODE_LOGIN"));
    }

    /**
     * 根据 Token 写入用户ID
     */
    @Post
    public Result<?> setUserIdByToken(@AutoParam String token, @AutoParam String userid) {
        Token t = tokenController.findByToken(token).get();
        // 写入用户ID
        t.setExtra(userid);
        // 保存更新
        tokenController.save(t);
        // 状态
        return Result.HTTP200();
    }

    /**
     * 根据 Token 获取用户 ID
     */
    @Get(hostAuthority = HostAuthority.HostAuthorityEnum.CODE_LOGIN)
    public Result<Map<String, Object>> getUserByToken(@AutoParam String token) {
        Token t = tokenController.findByToken(token).get();
        String userUuid = t.getExtra();

        if (ClassUtils.isBlank(userUuid)) {
            return Result.HTTP200(null);
        }

        U user = repository.findByUuid(userUuid);

        if (user == null) {
            return Result.HTTP200(null);
        }

        // 返回结果
        return Result.HTTP200(this.setToken(user));
    }

    public Result<U> findByUid(String uid) {
        return Result.data(repository.findByUid(uid));
    }

    public Result<String> save(U entity) {
        try {
            keyLock.lock(this.getClass().getName() + "-Save");

            if (StringUtils.isBlank(entity.getUid())) {
                this.setUid(entity);
            }

            return super.controller.save(entity);
        } catch (InterruptedException e) {
            return Result.HTTP500().setMessage("线程锁异常").putMessage(e.getMessage()).toObject();
        } finally {
            keyLock.unlock(this.getClass().getName() + "-Save");
        }
    }

    protected void setUid(U user) {
        Result<Increase> increase = increaseController.get(this.getEntity().getSimpleName(), this.prefix, 1000L);

        if (increase.isBlank()) {
            throw new RuntimeException(increase.getMessage());
        }

        user.setUid(increase.getData().getId());
    }

    public Integer getTodayNewUsersNumber() {
        return repository.findTodayNewUsersNumber();
    }

    public Integer getYesterdayNewUsersNumber() {
        return repository.findYesterdayNewUsersNumber();
    }


    // --------   注册   ----------

    /**
     * 发送注册验证码，首次发送，根据验证码
     */
    @Post(title = "发送注册验证码（首次）")
    public Result<?> sendRegisterCode(@AutoParam(title = "手机号码") String phone, @AutoParam(title = "验证码") String code, @AutoParam(title = "验证码实体ID") String validate) throws Exception {
        if (validateCodeController.verify(getEntity().getSimpleName().toUpperCase() + "_REGISTER", validate, code).isInvalid()) {
            return Result.HTTP400("验证码错误！", "CODE_ERROR");
        }

        // 判断是否已存在对应的手机号码
        if (repository.existsByPhone(phone)) {
            return Result.HTTP400("当前号码已被注册，请重新输入或登录！", "NUMBER_PRESENCE");
        }

        // 发送手机验证码
        String id = validateCodeController.sendPhoneCode(phone, "REGISTER_PHONE_CODE");

        Map<String, String> res = new HashMap<>();
        res.put("id", id);
        res.put("token", tokenController.getTokenStr(String.format("%s_REGISTER_PHONE_TOKEN", getEntity().getSimpleName().toUpperCase()), phone));

        // 返回 token
        return Result.HTTP200(res);
    }

    @Post(title = "再次发送验证码")
    public Result<?> sendRegisterCodeAgain(@AutoParam(title = "手机号码") String phone, @AutoParam(title = "Token") String token) throws Exception {
        return sendPhoneCode("REGISTER", token, phone);
    }

    /**
     * 发起注册
     */
    @Post
    public Result<?> register(@AutoParam U u, @AutoParam(title = "验证码实体ID") String validate, @AutoParam String code, @AutoParam(type = AutoParamType.JSON) JemmyJson param) {
        if (validateCodeController.verify("REGISTER_PHONE_CODE", validate, code, u.getPhone()).isInvalid()) {
            return Result.HTTP400("验证码错误！", "CODE_ERROR");
        }

        // 前置事件
        beforeRegister(u, param);

        // 保存
        controller.save(u).throwout();

        // 后置事件
        afterRegister(u, param);

        Map<String, Object> map = new HashMap<>();

        map.put("userinfo", u);
        map.put("id", u.getUuid());
        map.put("token", tokenController.getTokenStr(String.format("%s_ACCOUNTS_TOKEN", getEntity().getSimpleName().toUpperCase()), u.getUuid()));

        return Result.HTTP200(map);
    }

    // --------   登录   ----------

    /**
     * 账号密码登录
     */
    @Post(title = "登录")
    public Result<Map<String, Object>> login(@AutoParam String account, @AutoParam(required = false) String password, @AutoParam(required = false) String validate, @AutoParam(required = false) String code) {
        if (password == null && (validate == null || code == null)) {
            return Result.HTTP400("密码或验证码不能为空！", "PASSWORD_OR_CODE_NOT_NULL");
        }

        U u = repository.findByUsernameOrPhone(account, account);

        if (u == null) {
            return Result.HTTP400("Account does not exist!", "NOT_EXIST");
        }

        if (password == null) {
            if (validateCodeController.verify("LOGIN_PHONE_CODE", validate, code, u.getPhone()).isInvalid()) {
                return Result.HTTP400("验证码错误！", "CODE_ERROR");
            }
        } else {
            if (!PasswordController.verify(u.getPassword(), password)) {
                return Result.HTTP400("Wrong password!", "WRONG_PASSWORD");
            }
        }

        if (!u.getEnable()) {
            return Result.HTTP400("当前账号尚未启用，请联系管理员！", "DISABLED");
        }

        Map<String, Object> map = new HashMap<>();

        map.put("userinfo", u);
        map.put("id", u.getUuid());
        map.put("token", tokenController.getTokenStr(String.format("%s_ACCOUNTS_TOKEN", getEntity().getSimpleName().toUpperCase()), u.getUuid()));

        return Result.HTTP200(map);
    }

    @Post(title = "匿名登录")
    public Result<Map<String, Object>> anonymityLogin() {
        U u = UserUtils.getUser(entity);

        u.setLogin(true);
        u.save();

        Map<String, Object> map = new HashMap<>();

        map.put("userinfo", u);
        map.put("id", u.getUuid());
        map.put("token", tokenController.getTokenStr(String.format("%s_ACCOUNTS_TOKEN", getEntity().getSimpleName().toUpperCase()), u.getUuid(), TokenController.MONTH_PERIOD));

        return Result.HTTP200(map);
    }

    /**
     * 密码登录
     */
    @Post(title = "密码登录")
    public Result<Map<String, Object>> loginByPassword(@AutoParam String account, @AutoParam String password, @AutoParam String validate, @AutoParam String code) {
        if (validateCodeController.verify("USER_PASSWORD_LOGIN", validate, code).isInvalid()) {
            return Result.HTTP400("验证码错误！", "CODE_ERROR");
        }

        U u = repository.findByUsernameOrPhone(account, account);

        if (u == null) {
            return Result.HTTP400("Account does not exist!", "NOT_EXIST");
        }

        if (u.getPassword() == null) {
            return Result.HTTP400("当前账号尚未设置密码！", "NOT_SET_PASSWORD");
        }

        if (!PasswordController.verify(u.getPassword(), password)) {
            return Result.HTTP400("Wrong password!", "WRONG_PASSWORD");
        }

        if (!u.getEnable()) {
            return Result.HTTP400("当前账号尚未启用，请联系管理员！", "DISABLED");
        }

        Map<String, Object> map = new HashMap<>();

        map.put("userinfo", u);
        map.put("id", u.getUuid());
        map.put("token", tokenController.getTokenStr(String.format("%s_ACCOUNTS_TOKEN", getEntity().getSimpleName().toUpperCase()), u.getUuid(), TokenController.SEVEN_DAY_PERIOD));

        return Result.HTTP200(map);
    }

    /**
     * 发送登录验证码（首次）
     */
    @Post(title = "发送登录验证码（首次）")
    public Result<?> sendLoginCode(@AutoParam(title = "手机号码") String phone, @AutoParam(title = "验证码") String code, @AutoParam(title = "验证码实体ID") String validate) throws Exception {
        if (validateCodeController.verify(getEntity().getSimpleName().toUpperCase() + "_LOGIN", validate, code).isInvalid()) {
            return Result.HTTP400("验证码错误！", "CODE_ERROR");
        }

        // 判断是否已存在对应的手机号码
        if (!repository.existsByPhone(phone)) {
            return Result.HTTP400("当前号码未注册，请重新输入或注册！", "NUMBER_NOT_PRESENCE");
        }

        // 发送手机验证码
        return sendPhoneCode("LOGIN", phone);
    }

    @Post(title = "再次发送验证码")
    public Result<?> sendLoginCodeAgain(@AutoParam(title = "手机号码") String phone, @AutoParam(title = "Token") String token) throws Exception {
        return sendPhoneCode("LOGIN", token, phone);
    }

    @Post(title = "发送登录注册验证码（首次）")
    public Result<?> sendLoginOrRegisterCode(@AutoParam(title = "手机号码") String phone, @AutoParam(title = "验证码") String code, @AutoParam(title = "验证码实体ID") String validate) throws Exception {
        if (validateCodeController.verify(getEntity().getSimpleName().toUpperCase() + "_LOGIN_REGISTER", validate, code).isInvalid()) {
            return Result.HTTP400("验证码错误！", "CODE_ERROR");
        }
        // 发送手机验证码
        return sendPhoneCode("LOGIN_REGISTER", phone);
    }

    @Post(title = "再次发送登录注册验证码")
    public Result<?> sendLoginOrRegisterCodeAgain(@AutoParam(title = "手机号码") String phone, @AutoParam(title = "Token") String token) throws Exception {
        return sendPhoneCode("LOGIN_REGISTER", token, phone);
    }

    @Post(title = "手机验证码登录或注册")
    public Result<Map<String, Object>> loginOrRegisterByPhone(@AutoParam String phone, @AutoParam String validate, @AutoParam String code) throws NoSuchMethodException, InvocationTargetException, InstantiationException, IllegalAccessException {
        if (validateCodeController.verify(String.format("%s_LOGIN_REGISTER_PHONE_CODE", getEntity().getSimpleName().toUpperCase()), validate, code, phone).isInvalid()) {
            return Result.HTTP400("验证码错误！", "CODE_ERROR");
        }

        U u = repository.findByPhone(phone);

        if (u == null) {
            u = getEntity().getConstructor().newInstance();

            u.setUsername("匿名用户");
            u.setLogin(true);
            u.setPhone(phone);
            // Set uid
            this.setUid(u);

            // 执行保存
            u.save();
        }

        Map<String, Object> map = new HashMap<>();

        map.put("userinfo", u);
        map.put("id", u.getUuid());
        map.put("token", tokenController.getTokenStr(String.format("%s_ACCOUNTS_TOKEN", getEntity().getSimpleName().toUpperCase()), u.getUuid(), TokenController.SEVEN_DAY_PERIOD));

        return Result.HTTP200(map);
    }


    // --------   密码管理   ----------

    /**
     * 修改密码
     */
    @Post(title = "修改密码")
    public Result<?> updatePassword(@AutoParam(required = false, title = "原密码") String oldPassword, @AutoParam(title = "新密码") String newPassword, @AutoParam(title = "验证码") String code, @AutoParam(title = "验证码实体ID") String validate) {
        if (validateCodeController.verify(getEntity().getSimpleName().toUpperCase() + "_CHANGE_PASSWORD", validate, code).isInvalid()) {
            return Result.HTTP400("验证码错误！", "CODE_ERROR");
        }

        U user = UserUtils.getUser(entity);

        if (ClassUtils.isExist(user.getPassword()) && ClassUtils.isBlank(oldPassword)) {
            return Result.HTTP400("原密码不能为空！", "OLD_PASSWORD_NOT_NULL");
        }

        if (ClassUtils.isBlank(user.getPassword())) {
            user.setPassword(passwordController.create(newPassword));
        } else if (!PasswordController.verify(user.getPassword(), oldPassword)) {
            return Result.HTTP400("原密码错误！", "OLD_PASSWORD_ERROR");
        } else {
            user.setPassword(passwordController.change(user.getPassword(), newPassword));
        }

        return controller.save(user).toEmpty();
    }

    // --------   手机号码管理   ----------
    @Post(title = "发送原手机号码验证码")
    public Result<?> sendOriginalPhoneCode(@AutoParam(title = "验证码") String code, @AutoParam(title = "验证码实体ID") String validate) throws Exception {
        U user = UserUtils.getUser(entity);

        if (ClassUtils.isBlank(user.getPhone())) {
            return Result.HTTP400("当前用户未绑定手机号码！", "PHONE_NOT_BIND");
        }

        if (validateCodeController.verify(ENTITY_NAME + "_CHANGE_PHONE", validate, code).isInvalid()) {
            return Result.HTTP400("验证码错误！", "CODE_ERROR");
        }

        return sendPhoneCode("CHANGE_PHONE", user.getPhone());
    }

    @Post(title = "发送修改手机号码验证码")
    public Result<?> sendUpdatePhoneCode(@AutoParam(title = "新手机号码") String phone, @AutoParam(title = "验证码") String code, @AutoParam(title = "验证码实体ID") String validate) throws Exception {
        U user = UserUtils.getUser(entity);

        if (ClassUtils.isBlank(user.getPhone())) {
            return Result.HTTP400("当前用户已绑定手机号码，需要验证原手机号码！", "NEED_ORIGINAL_PHONE_VERIFY");
        }

        if (validateCodeController.verify(ENTITY_NAME + "_CHANGE_PHONE", validate, code).isInvalid()) {
            return Result.HTTP400("验证码错误！", "CODE_ERROR");
        }

        return sendPhoneCode("CHANGE_PHONE_NEW", phone);
    }

    @Post(title = "验证原手机号码并发送新手机验证码")
    public Result<?> verifyOriginalPhoneCodeAndSendNewPhoneCode(@AutoParam(title = "新手机号码") String phone, @AutoParam(title = "验证码") String code, @AutoParam(title = "验证码实体ID") String validate) throws Exception {
        U user = UserUtils.getUser(entity);

        if (validateCodeController.verify(ENTITY_NAME + "_CHANGE_PHONE_PHONE_CODE", validate, code, user.getPhone()).isInvalid()) {
            return Result.HTTP400("验证码错误！", "CODE_ERROR");
        }

        return sendPhoneCode("CHANGE_PHONE_NEW", phone);
    }

    @Post(title = "修改手机号码")
    public Result<?> updatePhone(@AutoParam(title = "新手机号码") String phone, @AutoParam(title = "验证码") String code, @AutoParam(title = "验证码实体ID") String validate) throws Exception {
        U user = UserUtils.getUser(entity);

        if (validateCodeController.verify(ENTITY_NAME + "_CHANGE_PHONE_NEW_PHONE_CODE", validate, code, phone).isInvalid()) {
            return Result.HTTP400("验证码错误！", "CODE_ERROR");
        }

        user.setPhone(phone);

        return controller.save(user);
    }

    // --------   积分管理   ----------
    @Get(title = "获取积分信息")
    public Result<Map<String, Object>> getPointsInfo() {
        U user = UserUtils.getUser(entity);

        Map<String, Object> res = new HashMap<>();

        res.put("points", ClassUtils.def(user.getPoints(), 0L));
        res.put("total", SpringBeanUtils.getBean(UserPointController.class).getTotalPoints(entity.getSimpleName(), user.getUuid()));

        return Result.HTTP200(res);
    }

    @Get(title = "获取积分余额")
    public Result<Long> getPoints() {
        return Result.HTTP200(ClassUtils.def(UserUtils.getUser().getPoints(), 0L));
    }

    @Post(title = "转赠积分")
    public Result<?> transferPoints(@AutoParam(title = "接收者UID") String uid, @AutoParam(title = "接收者手机号码", required = false) String phone, @AutoParam(title = "积分数量") Long points) {
        U user = UserUtils.getUser(entity);

        if (points <= 0) {
            return Result.HTTP400("积分数量必须大于0！", "POINTS_NOT_LESS_THAN_ZERO");
        }

        if (points > user.getPoints()) {
            return Result.HTTP400("积分不足！", "POINTS_NOT_ENOUGH");
        }

        U receiver = repository.findByUid(uid);

        if (ClassUtils.isBlank(receiver)) {
            return Result.HTTP400("接收用户不存在！", "RECEIVER_NOT_EXIST");
        }

        if (ClassUtils.isExist(phone) && !phone.equals(receiver.getPhone())) {
            return Result.HTTP400("接收用户手机号码校验错误！", "RECEIVER_PHONE_ERROR");
        }

        if (receiver.getUuid().equals(user.getUuid())) {
            return Result.HTTP400("不能转赠给自己！", "CAN_NOT_TRANSFER_TO_SELF");
        }

        receiver.setPoints(receiver.getPoints() + points);
        UserPointController.record(entity.getSimpleName(), receiver.getUuid(), points, String.format("接收来自%s的转赠", user.getUuid()));
        receiver.save();

        user.setPoints(user.getPoints() - points);
        UserPointController.record(entity.getSimpleName(), user.getUuid(), -points, String.format("转赠给%s", receiver.getUuid()));
        user.save();

        return Result.HTTP200();
    }

    /**
     * 写入积分收支
     * @param user 用户
     * @param points 积分（正为增加，负为减少）
     * @param remark 备注
     */
    public void setPoints(U user, Long points, String remark) {
        if (points < 0 && Math.abs(points) > user.getPoints()) {
            throw new ResultException(Result.HTTP400("积分不足！", "POINTS_NOT_ENOUGH"));
        }

        user.setPoints(user.getPoints() + points);
        UserPointController.record(entity.getSimpleName(), user.getUuid(), points, remark);
        user.save();
    }

    public void setPoints(String userUuid, Long points, String remark) {
        setPoints(controller.findByUuid(userUuid).get(), points, remark);
    }


    // --------   用户信息管理   ----------
    @Post(title = "修改信息")
    public Result<?> updateInfo(@AutoParam(title = "用户信息") JemmyJson info, @AutoParam(account = true) U user) {
        Set<String> keys = info.keySet();

        ParamParse parse = new ParamParse(info);

        for (String key : keys) {
            switch (key) {
                case "avatar":
                    user.setAvatar(parse.getEntity("avatar", ResourceImage.class));
                    break;
                case "username":
                    user.setUsername(parse.getString("username"));
                    break;
            }
        }

        return controller.save(user);
    }


    // --------   公共方法   ----------
    protected Result<Map<String, String>> sendPhoneCode(String nature, String phone) throws Exception {
        return sendPhoneCode(nature, null, phone);
    }

    private Result<Map<String, String>> sendPhoneCode(String nature, String token, String phone) throws Exception {
        if (token != null && !tokenController.getStatus(token, String.format("%s_%s_PHONE_TOKEN", ENTITY_NAME, nature), phone)) {
            return Result.HTTP400("Token 已失效", "CODE_ERROR");
        }

        // 发送手机验证码
        String id = validateCodeController.sendPhoneCode(phone, String.format("%s_%s_PHONE_CODE", ENTITY_NAME, nature));

        Map<String, String> res = new HashMap<>();
        res.put("id", id);

        if (token == null) {
            res.put("token", tokenController.getTokenStr(String.format("%s_%s_PHONE_TOKEN", ENTITY_NAME, nature), phone));
        }

        // 返回成功
        return Result.HTTP200(res);
    }

    private U findByAuthorization(String name, String value) {
        Authorization authorization = authorizationController.getAuthorization(ENTITY_NAME, name, value);

        if (authorization != null) {
            return repository.findByAuthorizationIn(new ArrayList<>() { { add(authorization); }});
        }

        return null;
    }
}
