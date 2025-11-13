package com.jemmy.framework.component.order.substance.message;

public enum OrderMessageTemp {

    WAITING_ACCEPT("下单成功，请等候商家接单（如超时未接单，将原额返回）"),
    WAITING_DELIVERED("商家已接单，正在备货中..."),
    WAITING_GET("商家已接单，请按预约时间前往取货"),
    WAITING_SHIPMENTS("商家已接单，正在备货中..."),
    WAITING_RECEIPT("商家已发货，请耐心等待"),
    WAITING_COMMENT("商品已签收，请对本次服务进行评价"),
    SUCCESS("订单已完成，如有问题可联系客服，祝您生活愉快！");

    private final String message;

    OrderMessageTemp(String message) {
        this.message = message;
    }

    public String getMessage() {
        return message;
    }
}
