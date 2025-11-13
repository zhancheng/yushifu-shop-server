package com.jemmy.framework.admin.allowlist;

import com.jemmy.config.RequestPath;
import com.jemmy.framework.admin.account.AdminAccountController;
import com.jemmy.framework.admin.account.AdminAccount;
import com.jemmy.framework.auto.admin.Admin;
import com.jemmy.framework.auto.admin.AutoAdmin;
import com.jemmy.framework.auto.api.annotation.Post;
import com.jemmy.framework.auto.param.AutoParam;
import com.jemmy.framework.controller.ControllerAttr;
import com.jemmy.framework.controller.JpaController;
import com.jemmy.framework.utils.request.CookieUtils;
import com.jemmy.framework.utils.request.RequestUtils;
import com.jemmy.framework.utils.result.Result;

import java.util.Objects;

@ControllerAttr
public class AllowlistController extends JpaController<Allowlist, AllowlistRepository> {

    @AutoAdmin
    public static class _ADMIN extends Admin<Allowlist, AllowlistController> {

        private final AdminAccountController adminAccountController;

        public _ADMIN(AdminAccountController adminAccountController) {
            this.adminAccountController = adminAccountController;
        }

        @Override
        @Post(path = RequestPath.ADMIN)
        public Result<String> save(@AutoParam Allowlist entity) {

            // 查找管理员数据
            Result<AdminAccount> result = adminAccountController.controller.findByUuid(CookieUtils.get(Objects.requireNonNull(RequestUtils.getServlet()), "admin_id"));

            if (result.isBlank()) {
                return result.toObject();
            }

            entity.setCreator(result.getData().getUsername());

            return super.save(entity);
        }
    }

    public Boolean existsByIp(String ip) {
        return repository.existsByIp(ip);
    }

}
