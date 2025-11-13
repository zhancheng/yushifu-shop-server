package com.jemmy.shop.order;

import com.jemmy.framework.auto.page.AdminPage;
import com.jemmy.framework.auto.page.operating.Message;
import com.jemmy.framework.auto.page.operating.Operating;
import com.jemmy.framework.auto.page.operating.OperatingType;
import com.jemmy.framework.auto.page.operating.TableOperating;
import com.jemmy.shop.order.entity.Delivery;
import org.springframework.web.bind.annotation.RequestMethod;

public class OrderOperating {

    Operating receiving = new Operating(OperatingType.REQUEST, "接单", "*{api}/Receiving?uuid=&{uuid}", "&{paymentStatus} == '已支付' && &{orderStatus} == '正常' && (&{transportStatus} == '待接单' || !&{transportStatus})", RequestMethod.POST);

    Operating delivery = new Operating(OperatingType.FORM, "发货", "*{api}/Delivery?uuid=&{uuid}", "&{paymentStatus} == '已支付' && &{orderStatus} == '正常' && &{transportStatus} == '待发货' && &{address} && &{pathway} != '无需配送'", RequestMethod.POST, AdminPage.getFormStructure(Delivery.class));

    Operating virtualDelivery = new Operating(OperatingType.REQUEST, "虚拟商品发货", "*{api}/VirtualDelivery?uuid=&{uuid}", "&{paymentStatus} == '已支付' && &{orderStatus} == '正常' && &{transportStatus} == '待发货' && &{pathway} == '无需配送'", RequestMethod.POST);

    Operating refund = new Operating(OperatingType.REQUEST, "退款", "*{api}/Refund?uuid=&{uuid}", "&{paymentStatus} == '已支付'").setMethod(RequestMethod.POST).setBackground("red").setMsg(new Message("是否确认退款，退款后不可撤销！"));

    Operating detail = new Operating(OperatingType.ENTITY, "详情", "*{api}/FindByUuid?uuid=&{uuid}", "&{paymentStatus} == '已支付' || &{paymentStatus} == '未支付'");

}
