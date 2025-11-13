package com.jemmy.framework.component.promote.config;

import com.jemmy.framework.annotation.FieldAttr;
import com.jemmy.framework.auto.page.annotation.field.CreateAttr;

public class PromoteGrade {

    @FieldAttr("等级")
    private Integer grade;

    @FieldAttr("升级条件（推广人数）")
    private Integer people;

    @FieldAttr("收益比例（单位：小数化百分率）")
    @CreateAttr(placeholder = "收益比例，值为小数化百分率，例：80% = 0.8")
    private Double ratio;

    public Integer getGrade() {
        return grade;
    }

    public void setGrade(Integer grade) {
        this.grade = grade;
    }

    public Integer getPeople() {
        return people;
    }

    public void setPeople(Integer people) {
        this.people = people;
    }

    public Double getRatio() {
        return ratio;
    }

    public void setRatio(Double ratio) {
        this.ratio = ratio;
    }
}
