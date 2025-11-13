package com.jemmy.framework.controller;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.MappedSuperclass;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.util.Date;

@MappedSuperclass
@EntityListeners(AuditingEntityListener.class)
public class SilentEntityKey extends EntityKey {

    @Override
    @JsonIgnore
    public String getUuid() {
        return super.getUuid();
    }

    @Override
    @JsonIgnore
    public Date getCreatedDate() {
        return super.getCreatedDate();
    }

    @Override
    @JsonIgnore
    public Date getModifiedDate() {
        return super.getModifiedDate();
    }

    @Override
    @JsonIgnore
    public Integer getStatus() {
        return super.getStatus();
    }
}
