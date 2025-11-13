package com.jemmy.framework.component.user.sign_in;

import com.jemmy.framework.auto.api.annotation.AutoAPI;
import com.jemmy.framework.auto.api.annotation.Get;
import com.jemmy.framework.auto.api.annotation.Post;
import com.jemmy.framework.component.json.JemmyJson;
import com.jemmy.framework.component.user.UserController;
import com.jemmy.framework.component.user.UserRegistrar;
import com.jemmy.framework.component.user.UserUtils;
import com.jemmy.framework.controller.JpaController;
import com.jemmy.framework.exception.ResultException;
import com.jemmy.framework.utils.result.Result;
import jakarta.persistence.Query;

import java.math.BigInteger;

@AutoAPI
public class SignInController extends JpaController<SignIn, SignInRepository> {

    @Post
    public Result<?> save() {
        String userEntity = UserUtils.getUserEntity();
        String userUuid = UserUtils.getUserId();

        try {
            controller.keyLock.lock(userEntity + userUuid + "_SignInSave");

            if (repository.getCountToday(userEntity, userUuid) > 0) {
                return Result.HTTP203("今日已签到");
            }

            controller.transaction.execute(status -> {
                SignIn signIn = new SignIn(userEntity, userUuid);

                long points;

                String bp = SignInConfig.bonusPoints;

                if (bp.matches("^\\d+$")) {
                    points = Long.parseLong(bp);
                } else if (bp.matches("^n\\+\\d+$")) {
                    String[] split = bp.split("\\+");
                    int num = Integer.parseInt(split[0]);
                    int continuity = getContinuity(userEntity, userUuid);
                    points = (long) num + (continuity + 1);
                } else if (bp.matches("^\\d+n$")) {
                    String[] split = bp.split("n");
                    int num = Integer.parseInt(split[0]);
                    int continuity = getContinuity(userEntity, userUuid);
                    points = (long) num * (continuity + 1);
                } else {
                    points = 0L;
                }

                UserController<?,?> userController = UserRegistrar.get(userEntity);
                // 写入积分记录
                userController.setPoints(userUuid, points, "签到积分奖励");
                // 保存签到记录
                controller.save(signIn).throwout();

                return true;
            });

            return Result.HTTP200();
        } catch (InterruptedException e) {
            return Result.<String>HTTP500("Thread lock exception").putMessage(e.getMessage());
        } finally {
            controller.keyLock.unlock(userEntity + userUuid + "_SignInSave");
        }
    }

    @Get
    public Result<JemmyJson> getSignInInfo() {
        String userEntity = UserUtils.getUserEntity();
        String userUuid = UserUtils.getUserId();

        JemmyJson json = new JemmyJson();

        // 查询签到日期
        Query dateQuery = controller.entityManager.createNativeQuery(String.format("SELECT DATE(created_date) FROM sign_in WHERE user_entity = '%s' AND user_uuid = '%s' AND DATE(created_date) BETWEEN DATE_SUB(CURDATE(), INTERVAL 3 DAY) AND CURDATE();", userEntity, userUuid));

        json.put("continuity", getContinuity(userEntity, userUuid));
        json.put("date", dateQuery.getResultList());
        json.put("bonusPoints", SignInConfig.bonusPoints);

        return Result.HTTP200(json);
    }

    /**
     * 查询连续签到天数
     */
    private Integer getContinuity(String userEntity, String userUuid) {
        Query continuityQuery = controller.entityManager.createNativeQuery(String.format("WITH ranked AS (SELECT user_uuid, user_entity, created_date, ROW_NUMBER() OVER (PARTITION BY user_uuid ORDER BY created_date DESC) AS rn, DATEDIFF(CURDATE(), created_date) AS diff FROM sign_in) SELECT COUNT(*) AS streak_days FROM ranked WHERE (diff = rn - 1 or diff = rn) AND user_entity = '%s' AND user_uuid = '%s';", userEntity, userUuid));
        Object result = continuityQuery.getResultList().getFirst();
        if (result instanceof BigInteger) {
            return ((BigInteger) result).intValue();
        }
        return ((Long) result).intValue();
    }

}
