package com.jemmy.framework.component.user.point;

import com.jemmy.framework.auto.api.annotation.AutoAPI;
import com.jemmy.framework.auto.api.annotation.Get;
import com.jemmy.framework.auto.param.AutoParam;
import com.jemmy.framework.component.user.UserUtils;
import com.jemmy.framework.controller.JpaController;
import com.jemmy.framework.utils.ClassUtils;
import com.jemmy.framework.utils.request.RequestPage;
import com.jemmy.framework.utils.result.Result;
import org.springframework.data.domain.Page;

import java.math.BigDecimal;

@AutoAPI
public class UserPointController extends JpaController<UserPoint, UserPointRepository> {

    @Get
    public Result<Page<UserPoint>> findAllByUserToPage(@AutoParam RequestPage page) {
        return Result.HTTP200(controller.criteria.page(((spec, cb) -> spec.addPredicate(root -> cb.equal(root.get("userUuid"), UserUtils.getUserId()))
            .addPredicate(root -> cb.equal(root.get("userEntity"), UserUtils.getUserEntity()))), page.getPageable()));
    }

    /**
     * 记录积分
     */
    public static void record(String userEntity, String userUuid, Long point) {
        record(userEntity, userUuid, point, point > 0 ? "收入" : "支出");
    }

    /**
     * 记录积分
     */
    public static void record(String userEntity, String userUuid, Long point, String remark) {
        UserPoint record = new UserPoint();
        record.setUserEntity(userEntity);
        record.setUserUuid(userUuid);
        record.setPoint(point);
        record.setRemark(remark);
        record.save();
    }

    public Long getTotalPoints(String userEntity, String userUuid) {
        BigDecimal bigDecimal = repository.getTotalPoints(userEntity, userUuid);
        return ClassUtils.isExist(bigDecimal) ? bigDecimal.longValue() : 0L;
    }
}
