package com.jemmy.framework.component.order.substance.address;

import com.jemmy.framework.auto.api.annotation.AutoAPI;
import com.jemmy.framework.auto.api.annotation.Delete;
import com.jemmy.framework.auto.api.annotation.Get;
import com.jemmy.framework.auto.api.annotation.Post;
import com.jemmy.framework.auto.param.AutoParam;
import com.jemmy.framework.component.user.UserUtils;
import com.jemmy.framework.controller.JpaController;
import com.jemmy.framework.user.User;
import com.jemmy.framework.utils.result.Result;

import java.util.List;

@AutoAPI
public class PackageAddressController extends JpaController<PackageAddress, PackageAddressRepository> {

    @Get
    public Result<PackageAddress> findByUuid(@AutoParam String uuid) {
        return super.controller.examineFind(repository.findByUuidAndUser(uuid, UserUtils.getUser()));
    }

    @Post
    public Result<String> save(@AutoParam PackageAddress entity) {
        // 写入用户
        entity.setUser(UserUtils.getUser(User.class));
        // 保存
        return controller.save(entity);
    }

    @Get
    public Result<List<PackageAddress>> findAllByUser() {
        return Result.<List<PackageAddress>>HTTP200().setData(repository.findAllByUser(UserUtils.getUser()));
    }

    @Delete
    public Result<?> delete(@AutoParam String uuid) {
        repository.deleteByUuidAndUserUuid(uuid, UserUtils.getUserId(User.class));
        return Result.HTTP200();
    }

    /**
     * 写入默认地址
     */
    @Post
    public Result<?> setDefByUuid(@AutoParam String uuid) {
        controller.update(String.format("update package_address set def = CASE WHEN uuid = '%s' THEN true ELSE false END where user_uuid = '%s'", uuid, UserUtils.getUserId(User.class)));
        return Result.HTTP200();
    }
}
