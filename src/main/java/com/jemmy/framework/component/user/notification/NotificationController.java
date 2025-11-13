package com.jemmy.framework.component.user.notification;

import com.jemmy.framework.auto.api.annotation.AutoAPI;
import com.jemmy.framework.auto.api.annotation.Get;
import com.jemmy.framework.auto.api.annotation.Post;
import com.jemmy.framework.auto.param.AutoParam;
import com.jemmy.framework.component.user.UserUtils;
import com.jemmy.framework.controller.JpaController;
import com.jemmy.framework.utils.request.RequestPage;
import com.jemmy.framework.utils.result.Result;
import org.springframework.data.domain.Page;

@AutoAPI
public class NotificationController extends JpaController<Notification, NotificationRepository> {

    @Get
    public Result<Page<Notification>> findAllByUserToPage(@AutoParam RequestPage page) {
        return Result.HTTP200(repository.findAllByUserUuid(UserUtils.getUserId(), page.getPageable()));
    }

    @Post
    public Result<?> read(@AutoParam String uuid) {
        repository.updateReadStatus(1, uuid, UserUtils.getUserId());
        return Result.HTTP200();
    }

    @Get
    public Result<Boolean> getUnread() {
        return Result.HTTP200(repository.findUnreadCount(UserUtils.getUserId()));
    }
}
