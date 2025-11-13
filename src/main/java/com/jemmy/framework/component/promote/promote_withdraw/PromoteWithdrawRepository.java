package com.jemmy.framework.component.promote.promote_withdraw;

import com.jemmy.framework.component.promote.Promote;
import com.jemmy.framework.controller.JpaRepository;

import java.util.List;

public interface PromoteWithdrawRepository extends JpaRepository<PromoteWithdraw> {

    Boolean existsByPromoteAndAuditResult(Promote promote, Integer auditResult);

    List<PromoteWithdraw> findAllByPromote(Promote promote);
}
