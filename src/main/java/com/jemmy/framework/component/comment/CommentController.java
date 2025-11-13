package com.jemmy.framework.component.comment;

import com.jemmy.config.RequestPath;
import com.jemmy.framework.auto.admin.Admin;
import com.jemmy.framework.auto.admin.AutoAdmin;
import com.jemmy.framework.auto.admin.AutoMenu;
import com.jemmy.framework.auto.api.annotation.AutoAPI;
import com.jemmy.framework.auto.api.annotation.Delete;
import com.jemmy.framework.auto.api.annotation.Get;
import com.jemmy.framework.auto.api.annotation.Post;
import com.jemmy.framework.auto.param.AutoParam;
import com.jemmy.framework.auto.param.AutoParamType;
import com.jemmy.framework.component.comment.praise.PraiseController;
import com.jemmy.framework.component.resources.image.ResourceImage;
import com.jemmy.framework.component.user.UserUtils;
import com.jemmy.framework.component.weixin.WxUtils;
import com.jemmy.framework.controller.JpaController;
import com.jemmy.framework.user.User;
import com.jemmy.framework.utils.request.RequestPage;
import com.jemmy.framework.utils.result.Result;
import org.springframework.data.domain.Page;

import java.util.List;

@AutoAPI
public class CommentController extends JpaController<Comment, CommentRepository> {

    private final PraiseController praiseController;

    @AutoMenu(title = "评论审核", directory = "内容管理")
    @AutoAdmin(pages = AutoAdmin.Page.Table, operating = CommentOperation.class)
    public static class ADMIN extends Admin<Comment, CommentController> {}

    public CommentController(PraiseController praiseController) {
        this.praiseController = praiseController;
    }

    @Post
    public Result<String> save(@AutoParam String source, @AutoParam String identifier, @AutoParam String content, @AutoParam(required = false) List<ResourceImage> photos) {
        Comment comment = new Comment();

        User user = UserUtils.getUser();

        WxUtils.checkString(content, user.getAuthorizationValue("we_openid"));

        comment.setSource(source);
        comment.setIdentifier(identifier);
        comment.setContent(content);
        comment.setPhotos(photos);
        comment.setUser(user);

        return controller.save(comment);
    }

    @Delete
    public Result<?> delete(@AutoParam(type = AutoParamType.ID_TO_ENTITY) Comment comment) {
        User user = UserUtils.getUser();

        if (!comment.getUser().equals(user)) {
            return Result.HTTP403();
        }

        return controller.delete(comment.getUuid());
    }

    @Get
    public Result<Page<Comment>> findAllToPage(@AutoParam RequestPage page, @AutoParam String source, @AutoParam String identifier) {
        User user = UserUtils.getUser();

        Page<Comment> commentPage = repository.findAllBySourceAndIdentifier(source, identifier, page.getPageable());

        // 存在用户参数的时候，判断是否点赞
        if (user != null) {
            commentPage.map((v) -> {
                v.setIsPraise(praiseController.isPraise(user, v));
                return v;
            });
        }

        return Result.HTTP200(commentPage);
    }

    @Get(title = "获取平均分")
    public Result<Double> average(@AutoParam String source, @AutoParam String identifier) {
        return Result.HTTP200(repository.average(source, identifier).doubleValue());
    }

    public Comment random(String source, String identifier) {
        return repository.random(source, identifier);
    }

    @Get(path = RequestPath.ADMIN)
    public Result<?> checkByUuid(@AutoParam String uuid) {
        Comment comment = controller.findByUuid(uuid).get();
        // 设置状态值
        comment.setCheckStatus(1);
        return controller.save(comment).toEmpty();
    }
}
