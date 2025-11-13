package com.jemmy.framework.admin.config.href;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.jemmy.framework.admin.account.AdminAccountController;
import com.jemmy.framework.admin.authorization.AdminAccountAuthorization;
import com.jemmy.framework.admin.authorization.AdminAccountAuthorizationController;
import com.jemmy.framework.admin.config.href.entity.Menu;
import com.jemmy.framework.admin.config.href.entity.Page;
import com.jemmy.framework.auto.page.enums.MenuIcon;
import com.jemmy.framework.component.json.JemmyJson;
import com.jemmy.framework.utils.ClassUtils;
import com.jemmy.framework.utils.StringUtils;
import com.jemmy.framework.utils.file.ClassPathResourceReader;
import com.jemmy.framework.utils.result.Result;
import com.jemmy.framework.utils.result.ResultCode;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/AdminAPI/Config/HrefConfig")
public class AdminHrefController {
    private final AdminAccountAuthorizationController adminAccountAuthorizationController;

    private final AdminAccountController adminAccountController;

    private final static List<Menu> data = new ArrayList<>();

    private final static List<Menu> setting = new ArrayList<>();

    private final static List<Page> pages = new ArrayList<>();

    private final static AdminHref href;

    static {
        href = JemmyJson.toJavaObject(new ClassPathResourceReader("static/admin/config/href.json").getContent(), AdminHref.class);

        // 添加所有初始页面配置
        pages.addAll(href.getPages());

        // 将数组栈指向 pages 属性
        href.setPages(pages);

        for (Menu menu : href.getMenus()) {
            if (menu.getRoot().equals("data")) {
                List<Menu> childList = menu.getChild();
                if (childList != null) {
                    data.addAll(childList);
                }
            }
        }

        href.getMenus()
                .stream()
                .filter(v -> v.getRoot().equals("data"))
                .findAny()
                .ifPresent(menu -> menu.setChild(data));

        href.getSubmenus()
                .stream()
                .filter(v -> v.getRoot().equals("setting"))
                .findAny()
                .ifPresent(menu -> menu.setChild(setting));
    }

    public AdminHrefController(AdminAccountAuthorizationController adminAccountAuthorizationController,
                               AdminAccountController adminAccountController) {
        this.adminAccountAuthorizationController = adminAccountAuthorizationController;
        this.adminAccountController = adminAccountController;
    }

    @GetMapping("Get")
    public Result<AdminHref> get(HttpServletRequest request) throws JsonProcessingException {
        String accountUuid = request.getHeader("Authorization-ID");

        AdminHref adminHref;

        if (adminAccountController.isSuperAccount(accountUuid)) {
            adminHref = href;
        } else {
            List<AdminAccountAuthorization> authorizations = adminAccountAuthorizationController.findAllByAccountUuid(accountUuid);

            Map<String, AdminAccountAuthorization> authorizationMap = authorizations.stream().collect(java.util.stream.Collectors.toMap(AdminAccountAuthorization::getEntity, v -> v));

            ObjectMapper mapper = new ObjectMapper();
            adminHref = mapper.readValue(mapper.writeValueAsString(href), AdminHref.class);

            permissionVerification(adminHref.getMenus(), authorizationMap);
        }

        return Result.<AdminHref>of(ResultCode.HTTP200).setData(adminHref);
    }

    /**
     * 添加至数据菜单
     * @param keys menu 键值
     * @param menu menu 实体
     * @param page page 实体
     */
    public static void addData(List<String> keys, Menu menu, Page page) {
        add(keys, menu, data);

        // 设置标题
        page.setTitle(getTitle(keys) + page.getTitle());

        // 添加至页面数组
        pages.add(page);
    }

    public static void addData(List<String> keys, Menu menu) {
        add(keys, menu, data);
    }

    public static void addData(Page page) {
        // 添加至页面数组
        pages.add(page);
    }

    /**
     * 添加至设置菜单
     * @param keys menu 键值
     * @param menu menu 实体
     */
    public static void addSetting(List<String> keys, Menu menu, Page page) {
        add(keys, menu, setting);

        // 设置标题
        page.setTitle(getTitle(keys) + page.getTitle());

        // 添加至页面数组
        pages.add(page);
    }

    private static void add(List<String> keys, Menu menu, List<Menu> list) {
        for (String key : keys) {
            if (StringUtils.isExist(key)) {
                // 根据 key 查找是否存在相同名称的子菜单
                var o = list.stream().filter(v -> v.getName().equals(key)).findAny();

                Menu m;

                if (o.isPresent()) {
                    m = o.get();
                } else {
                    m = new Menu();

                    m.setName(key);
                    // 菜单图标为
                    m.setIcon(MenuIcon.MENU.getIcon());

                    list.add(m);
                }

                if (m.getChild() == null) {
                    m.setChild(new ArrayList<>());
                }

                list = m.getChild();
            }
        }

        list.add(menu);
    }

    private static String getTitle(List<String> keys) {
        var j = String.join(" - ", keys);

        return StringUtils.isExist(j) ? j + " - " : "";
    }

    private void permissionVerification(List<Menu> menus, Map<String, AdminAccountAuthorization> authorizationMap) {
        for (int i = 0; i < menus.size(); i++) {
            Menu menu = menus.get(i);

            if (ClassUtils.isExist(menu.getEntity()) && !authorizationMap.containsKey(menu.getEntity())) {
                menus.remove(menu);
                i--;
                continue;
            }

            List<Menu> child = menu.getChild();
            if (ClassUtils.isExist(child)) {
                permissionVerification(child, authorizationMap);

                if (child.isEmpty()) {
                    menus.remove(menu);
                    i--;
                }
            }
        }
    }
}