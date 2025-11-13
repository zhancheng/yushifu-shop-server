package com.jemmy.framework.admin.authorization;

import com.jemmy.config.RequestPath;
import com.jemmy.framework.auto.api.annotation.AutoAPI;
import com.jemmy.framework.auto.api.annotation.Get;
import com.jemmy.framework.utils.result.Result;

import java.util.List;

@AutoAPI("AdminAuthorization")
public class AdminAuthorizationController {

    @Get(path = RequestPath.ADMIN)
    public Result<List<AuthorizationItem>> getAllAuthorization() {
        return Result.HTTP200(AdminAuthorization.get());
    }

}
