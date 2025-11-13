package com.jemmy.framework.component.promote;

import com.jemmy.framework.annotation.FieldAttr;
import com.jemmy.framework.component.promote.promote_record.PromoteRecord;
import com.jemmy.framework.controller.EntityKey;
import com.jemmy.framework.user.User;
import jakarta.persistence.Entity;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;

import java.util.ArrayList;
import java.util.List;

@Entity
public class Promote extends EntityKey {

    @FieldAttr("推广等级")
    private Integer grade = 1;

    @ManyToOne
    @FieldAttr(value = "推广员", unique = true, required = true)
    private User promoter;

    @FieldAttr("推广记录")
    @OneToMany(mappedBy = "promote")
    private List<PromoteRecord> promoteRecords = new ArrayList<>();

    @FieldAttr("总佣金")
    private Integer totalCommission = 0;

    @FieldAttr("剩余佣金")
    private Integer remainingCommission = 0;

    public Integer getGrade() {
        return grade;
    }

    public void setGrade(Integer grade) {
        this.grade = grade;
    }

    public User getPromoter() {
        return promoter;
    }

    public void setPromoter(User promoter) {
        this.promoter = promoter;
    }

    public List<PromoteRecord> getPromoteRecords() {
        return promoteRecords;
    }

    public void setPromoteRecords(List<PromoteRecord> promoteRecords) {
        this.promoteRecords = promoteRecords;
    }

    public Integer getTotalCommission() {
        return totalCommission;
    }

    public void setTotalCommission(Integer totalCommission) {
        this.totalCommission = totalCommission;
    }

    public Integer getRemainingCommission() {
        return remainingCommission;
    }

    public void setRemainingCommission(Integer remainingCommission) {
        this.remainingCommission = remainingCommission;
    }
}
