package com.jemmy.framework.component.order.substance;

import com.jemmy.framework.annotation.FieldAttr;
import com.jemmy.framework.auto.page.annotation.field.TableAttr;
import com.jemmy.framework.auto.page.type.FieldType;
import com.jemmy.framework.auto.page.type.select.SelectField;
import com.jemmy.framework.component.order.Order;
import com.jemmy.framework.component.order.OrderUserCrucial;
import com.jemmy.framework.component.order.substance.address.PackageAddress;
import com.jemmy.framework.component.order.substance.delivery.DeliveryCompany;
import com.jemmy.framework.component.order.substance.message.OrderMessage;
import com.jemmy.framework.component.order.substance.message.OrderMessageController;
import com.jemmy.framework.component.order.substance.postage.PostageOrder;
import com.jemmy.framework.component.statistics.StatisticsCrucial;
import com.jemmy.framework.component.statistics.StatisticsEntity;
import com.jemmy.framework.component.user.User;
import com.jemmy.framework.controller.plusin.backup.Backup;
import com.jemmy.framework.registrar.ControllerRegistrar;
import com.jemmy.framework.utils.ClassUtils;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MappedSuperclass;
import jakarta.persistence.OneToOne;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.util.Date;

/**
 * 实物订单
 */

@Getter
@Setter
@MappedSuperclass
@StatisticsEntity(crucial = { StatisticsCrucial.class, OrderUserCrucial.class })
@EntityListeners(AuditingEntityListener.class)
public class SubstanceOrder<U extends User> extends Order<U> {

    @FieldAttr(type = FieldType.Price, value = "运费")
    private Integer postagePrice;

    @TableAttr(sequence = 6)
    @FieldAttr(value = "配送途径", required = true)
    @SelectField(fixed = { "1:快递", "2:配送", "3:自提", "4:堂食", "5:无需配送" })
    private Integer pathway;

    @FieldAttr("约定时间")
    private Date appointDate;

    @Backup
    @TableAttr(width = 700, sequence = 10)
    @FieldAttr("配送地址")
    @ManyToOne
    private PackageAddress address;

    @TableAttr(sequence = 9)
    @FieldAttr(value = "配送状态", filter = true)
    @SelectField(fixed = {
        "WAITING_ACCEPT:待接单",
        "WAITING_DELIVERED:待配送",
        "WAITING_GET:待取货",
        "WAITING_SHIPMENTS:待发货",
        "WAITING_RECEIPT:待收货",
        "WAITING_COMMENT:待评价",
        "SUCCESS:已完成"
    })
    private String transportStatus = "";

    @FieldAttr("备注")
    @TableAttr(sequence = 11, width = 500)
    private String remark;

    @FieldAttr(value = "快递单号")
    @TableAttr(sequence = 8, width = 300)
    private String expressNumber;

    @ManyToOne
    @SelectField
    @FieldAttr(value = "快递公司")
    @TableAttr(sequence = 7)
    private DeliveryCompany expressCompany;

    @FieldAttr("发货时间")
    @TableAttr(sequence = 9, width = 250)
    private Date deliveryDate;

    @FieldAttr("成交时间")
    @TableAttr(sequence = 10, width = 250)
    private Date transactionDate;

    @OneToOne
    @FieldAttr("运费")
    private PostageOrder postage;

    public void changeTransportStatus(String transportStatus) {
        this.transportStatus = transportStatus;

        if (ClassUtils.isBlank(transportStatus)) {
            return;
        }

        // 获取控制器
        OrderMessageController controller = ControllerRegistrar.get(OrderMessage.class);
        // 添加消息
        addMessage(controller.getOrderMessage(transportStatus));
    }
}
