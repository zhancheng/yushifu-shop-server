package com.jemmy.framework.component.promote.promote_withdraw;

import com.jemmy.framework.annotation.EntityAttr;
import com.jemmy.framework.annotation.FieldAttr;
import com.jemmy.framework.auto.page.annotation.field.TableAttr;
import com.jemmy.framework.auto.page.type.select.SelectField;
import com.jemmy.framework.auto.processor.FieldProcessor;
import com.jemmy.framework.auto.processor.ProcessorType;
import com.jemmy.framework.component.promote.Promote;
import com.jemmy.framework.controller.EntityKey;
import jakarta.persistence.Entity;
import jakarta.persistence.ManyToOne;

@Entity
@EntityAttr("推广提现申请")
public class PromoteWithdraw extends EntityKey {

    @ManyToOne
    @TableAttr(disable = true)
    private Promote promote;

    @FieldAttr("提现金额（单位：元）")
    @FieldProcessor(type = ProcessorType.PRICE)
    private Integer amount;

    @FieldAttr("用户ID")
    private String userId;

    @FieldAttr("手机号")
    private String phone;

    @FieldAttr("用户名")
    private String username;

    @FieldAttr(value = "审核状态", filter = true)
    @SelectField(fixed = { "审核中", "审核通过", "审核失败" })
    private Integer auditResult = 0;

    @FieldAttr("审核说明")
    private String message;

    public Promote getPromote() {
        return promote;
    }

    public void setPromote(Promote promote) {
        this.promote = promote;
    }

    public Integer getAmount() {
        return amount;
    }

    public void setAmount(Integer amount) {
        this.amount = amount;
    }

    public Integer getAuditResult() {
        return auditResult;
    }

    public void setAuditResult(Integer auditResult) {
        this.auditResult = auditResult;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }
}
