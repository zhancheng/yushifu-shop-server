package com.jemmy.framework.component.promote.promote_withdraw;

import com.jemmy.framework.auto.admin.Admin;
import com.jemmy.framework.auto.admin.AutoAdmin;
import com.jemmy.framework.auto.admin.AutoMenu;
import com.jemmy.framework.auto.api.annotation.AutoAPI;
import com.jemmy.framework.auto.api.annotation.Get;
import com.jemmy.framework.auto.api.annotation.Post;
import com.jemmy.framework.auto.param.AutoParam;
import com.jemmy.framework.component.promote.Promote;
import com.jemmy.framework.component.promote.config.PromoteWithdrawConfig;
import com.jemmy.framework.component.user.User;
import com.jemmy.framework.component.weixin.wxpay.WxPayController;
import com.jemmy.framework.controller.ControllerAttr;
import com.jemmy.framework.controller.JpaController;
import com.jemmy.framework.utils.CheckUtils;
import com.jemmy.framework.utils.request.IpUtil;
import com.jemmy.framework.utils.result.Result;
import com.jemmy.framework.utils.result.ResultCode;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@AutoAPI
@ControllerAttr
@Service
public class PromoteWithdrawController extends JpaController<PromoteWithdraw, PromoteWithdrawRepository> {

    @AutoMenu(title = "提现申请", directory = "推广管理", authority = "Promote")
    @AutoAdmin(pages = AutoAdmin.Page.Table, operating = PromoteWithdrawOperating.class)
    public static class _Page extends Admin<PromoteWithdraw, PromoteWithdrawController> {}

    @Post
    public Result<String> save(@AutoParam Promote promote, @AutoParam Integer amount) {

        Integer remaining = promote.getRemainingCommission();

        // 当前可用金额不足
        if (remaining < amount) {
            return Result.<String>of(ResultCode.HTTP203).setMessage("The current available amount is insufficient").setCode(2);
        }

        // 金额低于最低提现金额
        if (amount < PromoteWithdrawConfig.amount) {
            return Result.<String>of(ResultCode.HTTP203).setMessage("The amount is lower than the minimum cash withdrawal").setCode(3);
        }

        // 判断是否存在正在审核的提现记录
        if (repository.existsByPromoteAndAuditResult(promote, 0)) {
            return Result.<String>of(ResultCode.HTTP203).setMessage("There is currently a cash withdrawal under review").setCode(1);
        }

        User user = promote.getPromoter();

        PromoteWithdraw withdraw = new PromoteWithdraw();

        withdraw.setAmount(amount);
        withdraw.setPromote(promote);
        withdraw.setPhone(user.getPhone());
        withdraw.setUsername(user.getUsername());
        withdraw.setUserId(user.getUuid());

        return super.controller.save(withdraw);
    }

    @Get
    public Result<List<PromoteWithdraw>> findAllByPromote(@AutoParam Promote promote) {
        return Result.<List<PromoteWithdraw>>of(ResultCode.HTTP200).setData(repository.findAllByPromote(promote));
    }

    @Get
    public Result<Object> audit(@AutoParam String t, @AutoParam String i) {
        Result<PromoteWithdraw> result = super.controller.findByUuid(i);

        if (result.isBlank()) {
            return result.toObject();
        }

        // 检验参数 t 是否合法
        if (!CheckUtils.isMatch(t, "allow", "refuse")) {
            return Result.HTTP400("Parameter t is invalid");
        }

        PromoteWithdraw withdraw = result.getData();

        if (t.equals("allow")) {
            Result<Map<String, String>> res = WxPayController.createCorporatePayment(withdraw.getUuid(), withdraw.getPromote().getPromoter().getAuthorizationValue("we_openid"), withdraw.getAmount(), "佣金提现", IpUtil.getIpAddr());

            if (res.isBlank()) {
                return res.toObject();
            }

            // 写入审核成功结果
            withdraw.setAuditResult(1);
        } else {
            // 写入审核失败结果
            withdraw.setAuditResult(2);
        }

        // 保存
        super.controller.onlySave(withdraw);

        return Result.HTTP200();
    }
}
