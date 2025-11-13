package com.jemmy.framework.component.ssl;

import com.jemmy.framework.annotation.FieldAttr;
import com.jemmy.framework.auto.page.annotation.field.CreateAttr;
import com.jemmy.framework.auto.page.annotation.field.TableAttr;
import com.jemmy.framework.auto.page.type.select.SelectField;
import com.jemmy.framework.controller.EntityKey;
import com.jemmy.framework.utils.DateUtils;
import jakarta.persistence.Entity;
import jakarta.persistence.Transient;
import lombok.Getter;
import lombok.Setter;

import java.util.Calendar;
import java.util.Date;

@Getter
@Setter
@Entity(name = "ssl_certificate")
public class SSL extends EntityKey {

    @TableAttr(width = 300)
    @FieldAttr(value = "域名", required = true)
    private String domain;

    @Transient
    @CreateAttr(disable = true)
    @FieldAttr("剩余有效期")
    private String validDate;

    @FieldAttr(value = "路径", required = true)
    private String path;

    @FieldAttr(value = "有效期", required = true)
    @SelectField(fixed = {"3个月", "1年"})
    private Integer valid;

    @FieldAttr("部署日期")
    private Date deployDate;

    public String getValidDate() {
        if (deployDate == null) {
            return "已过期";
        }

        Date endDate;

        if (valid == 0) {
            endDate = DateUtils.add((Date) deployDate.clone(), Calendar.MONTH, 3);
        } else {
            endDate = DateUtils.add((Date) deployDate.clone(), Calendar.YEAR, 1);
        }

        Integer remainingDay = DateUtils.getRemainingDay(endDate);
        return remainingDay != null && remainingDay > 0 ? "剩余" + remainingDay + "天" : "已过期";
    }
}
