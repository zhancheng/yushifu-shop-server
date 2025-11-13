package com.jemmy.framework.component.promote;

import com.jemmy.framework.auto.admin.Admin;
import com.jemmy.framework.auto.admin.AutoAdmin;
import com.jemmy.framework.auto.api.annotation.AutoAPI;
import com.jemmy.framework.auto.api.annotation.Get;
import com.jemmy.framework.auto.param.AutoParam;
import com.jemmy.framework.component.order.Order;
import com.jemmy.framework.component.promote.config.PromoteConfig;
import com.jemmy.framework.component.promote.config.PromoteGrade;
import com.jemmy.framework.component.promote.promote_record.PromoteRecordController;
import com.jemmy.framework.controller.ControllerAttr;
import com.jemmy.framework.controller.JpaController;
import com.jemmy.framework.user.User;
import com.jemmy.framework.utils.result.Result;
import com.jemmy.framework.utils.result.ResultCode;

import java.util.List;

@AutoAPI
@ControllerAttr
public class PromoteController extends JpaController<Promote, PromoteRepository> {

    @AutoAdmin(pages = AutoAdmin.Page.Table)
    public static class _Page extends Admin<Promote, PromoteController> {}

    private final PromoteRecordController promoteRecordController;

    public PromoteController(PromoteRecordController promoteRecordController) {
        this.promoteRecordController = promoteRecordController;


    }

    @Get
    public Result<Promote> findByPromote(@AutoParam User user) {
        return super.controller.examineFind(repository.findByPromoter(user));
    }

    public Result<String> saveByOrder(Order<User> order) {
        User promote_user = order.getPromoteUser();

        Promote promote;

        Result<Promote> Result = findByPromote(promote_user);

        if (Result.isNormal()) {
            promote = Result.getData();
        } else {
            promote = new Promote();
            promote.setPromoter(promote_user);
        }

        // 等级
        Integer grade = getGrade(promote.getPromoteRecords().size());
        Double commission = getCommission(Double.valueOf(order.getPrice()) ,grade);

        promote.setGrade(grade);
        promote.setTotalCommission(promote.getTotalCommission() + commission.intValue());
        promote.setRemainingCommission(promote.getRemainingCommission() + commission.intValue());

        Promote p = controller.onlySave(promote);

        // 保存推广记录
        Result<String> recordResult = promoteRecordController.saveByOrderAndPromote(order, p, commission);

        if (recordResult.isBlank()) {
            return recordResult.toObject();
        }

        return Result.<String>of(ResultCode.HTTP200).setData(p.getUuid());
    }

    private Double getCommission(Double commission, Integer grade) {

        // 等级配置列表
        List<PromoteGrade> grades = PromoteConfig.grade;

        // 确保比例值不为空
        Double ratio = 0.2;

        for (PromoteGrade g : grades) {
            if (grade.equals(g.getGrade())) {
                ratio = g.getRatio();
            }
        }

        double res = Math.round((float) (commission * ratio));

        // 最低 1 分钱
        return res > 0 ? res : 1;
    }

    public Integer getGrade(Integer q) {
        int grade = 0;

        // 等级配置列表
        List<PromoteGrade> grades = PromoteConfig.grade;

        for (PromoteGrade g : grades) {
            if (q >= g.getPeople()) {
                grade++;
            } else {
                break;
            }
        }

        return grade == 0 ? 1 : grade;
    }

    public Integer getTotalCommission(User user) {
        return repository.findTotalCommissionByUser(user);
    }
}
