package com.jemmy.framework.admin.authorization;

import com.jemmy.config.RequestPath;
import com.jemmy.framework.admin.account.AdminAccount;
import com.jemmy.framework.auto.api.annotation.AutoAPI;
import com.jemmy.framework.auto.api.annotation.Get;
import com.jemmy.framework.auto.api.annotation.Post;
import com.jemmy.framework.auto.param.AutoParam;
import com.jemmy.framework.controller.JpaController;
import com.jemmy.framework.utils.result.Result;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@AutoAPI
public class AdminAccountAuthorizationController extends JpaController<AdminAccountAuthorization, AdminAccountAuthorizationRepository> {

    @Get(path = RequestPath.ADMIN)
    public Result<List<AdminAccountAuthorization>> getAllByAccountUuid(@AutoParam String adminAccountUuid) {
        return Result.HTTP200(findAllByAccountUuid(adminAccountUuid));
    }

    @Post(path = RequestPath.ADMIN)
    public Result<?> save(@AutoParam String adminAccountUuid, @AutoParam List<AdminAccountAuthorization> authorizations) {
        // 删除旧的
        repository.deleteAllByAccountUuid(adminAccountUuid);
        // 保存新的
        for (AdminAccountAuthorization authorization : authorizations) {
            authorization.setAccountUuid(adminAccountUuid);
        }
        repository.saveAll(authorizations);
        return Result.HTTP200();
    }

    public List<AdminAccountAuthorization> findAllByAccountUuid(String accountUuid) {
        return repository.findAllByAccountUuid(accountUuid);
    }

    public AdminAccountAuthorization findByAccountUuidAndEntity(String accountUuid, String entity) {
        return repository.findByAccountUuidAndEntity(accountUuid, entity);
    }

}
