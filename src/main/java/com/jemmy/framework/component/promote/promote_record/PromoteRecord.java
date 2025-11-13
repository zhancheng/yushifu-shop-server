package com.jemmy.framework.component.promote.promote_record;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.jemmy.framework.annotation.EntityAttr;
import com.jemmy.framework.annotation.FieldAttr;
import com.jemmy.framework.component.promote.Promote;
import com.jemmy.framework.controller.EntityKey;
import com.jemmy.framework.user.User;
import jakarta.persistence.Entity;
import jakarta.persistence.ManyToOne;

@Entity
@EntityAttr("推广记录")
public class PromoteRecord extends EntityKey {

    @FieldAttr("推广员")
    @ManyToOne
    private User promoteUser;

    @FieldAttr("推广客户")
    @ManyToOne
    private User client;

    @FieldAttr("交易额")
    private Double transaction;

    @FieldAttr("佣金")
    private Double commission;

    @FieldAttr("订单号")
    private String orderNumber;

    @FieldAttr("订单实体")
    private String orderEntity;

    @FieldAttr("订单类型")
    private String title;

    @ManyToOne
    private Promote promote;

    public User getPromoteUser() {
        return promoteUser;
    }

    public void setPromoteUser(User promoteUser) {
        this.promoteUser = promoteUser;
    }

    @JsonIgnore
    public Promote getPromote() {
        return promote;
    }

    public void setPromote(Promote promote) {
        this.promote = promote;
    }

    public User getClient() {
        return client;
    }

    public void setClient(User client) {
        this.client = client;
    }

    public Double getTransaction() {
        return transaction;
    }

    public void setTransaction(Double transaction) {
        this.transaction = transaction;
    }

    public Double getCommission() {
        return commission;
    }

    public void setCommission(Double commission) {
        this.commission = commission;
    }

    public String getOrderNumber() {
        return orderNumber;
    }

    public void setOrderNumber(String orderNumber) {
        this.orderNumber = orderNumber;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getOrderEntity() {
        return orderEntity;
    }

    public void setOrderEntity(String orderEntity) {
        this.orderEntity = orderEntity;
    }
}
