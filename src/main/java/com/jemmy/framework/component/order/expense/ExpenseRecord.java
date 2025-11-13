package com.jemmy.framework.component.order.expense;

import com.jemmy.framework.annotation.EntityAttr;
import com.jemmy.framework.annotation.FieldAttr;
import com.jemmy.framework.auto.page.type.FieldType;
import com.jemmy.framework.controller.EntityKey;
import jakarta.persistence.Entity;

@Entity
@EntityAttr("消费记录")
public class ExpenseRecord extends EntityKey {

    @FieldAttr("商品名称")
    private String name;

    @FieldAttr(value = "金额", type = FieldType.Price)
    private Integer price;

    @FieldAttr("订单号")
    private String orderNumber;

    @FieldAttr("订单实体")
    private String orderEntity;

    @FieldAttr("订单类型")
    private String title;

    @FieldAttr("订单ID")
    private String orderId;

    @FieldAttr("用户ID")
    private String userId;

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Integer getPrice() {
        return price;
    }

    public void setPrice(Integer price) {
        this.price = price;
    }

    public String getOrderNumber() {
        return orderNumber;
    }

    public void setOrderNumber(String orderNumber) {
        this.orderNumber = orderNumber;
    }

    public String getOrderEntity() {
        return orderEntity;
    }

    public void setOrderEntity(String orderEntity) {
        this.orderEntity = orderEntity;
    }

    public String getOrderId() {
        return orderId;
    }

    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }
}
