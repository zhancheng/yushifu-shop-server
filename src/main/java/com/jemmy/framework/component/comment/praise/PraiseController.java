package com.jemmy.framework.component.comment.praise;

import com.jemmy.framework.auto.api.annotation.AutoAPI;
import com.jemmy.framework.auto.api.annotation.Get;
import com.jemmy.framework.auto.api.annotation.Post;
import com.jemmy.framework.auto.param.AutoParam;
import com.jemmy.framework.auto.param.AutoParamType;
import com.jemmy.framework.auto.param.ParamMethod;
import com.jemmy.framework.component.comment.Comment;
import com.jemmy.framework.component.user.User;
import com.jemmy.framework.controller.JpaController;
import com.jemmy.framework.utils.result.Result;

@AutoAPI
public class PraiseController extends JpaController<Praise, PraiseRepository> {

    @Get
    public Result<?> cancel(@AutoParam(type = AutoParamType.ID_TO_ENTITY) Comment comment, @AutoParam(method = ParamMethod.HEADER, value = "User-ID") User user) {
        repository.deleteByUserAndComment(user, comment);
        return Result.HTTP200();
    }

    @Post
    public Result<String> save(@AutoParam Praise praise) {
        return controller.save(praise);
    }

    /**
     * 判断是否点赞
     * @param user 用户实体
     * @param comment 评论实体
     * @return 已点赞返回 true
     */
    public Boolean isPraise(User user, Comment comment) {
        return repository.existsByUserAndComment(user, comment);
    }
}
