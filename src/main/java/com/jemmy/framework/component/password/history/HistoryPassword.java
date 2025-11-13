package com.jemmy.framework.component.password.history;

import com.jemmy.framework.controller.EntityKey;
import jakarta.persistence.Entity;
import lombok.Data;

import java.util.Date;

@Data
@Entity
public class HistoryPassword extends EntityKey {

    private Date createDate;

    private String value;

    private String ip;

    private String passwordUuid;

    public HistoryPassword() {
    }

    public HistoryPassword(String passwordUuid, Date createDate, String value, String ip) {
        this.passwordUuid = passwordUuid;
        this.createDate = createDate;
        this.value = value;
        this.ip = ip;
    }
}
