package com.jemmy.framework.component.order;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.jemmy.framework.annotation.FieldAttr;
import com.jemmy.framework.auto.api.annotation.WebFilter;
import com.jemmy.framework.auto.page.annotation.field.CreateAttr;
import com.jemmy.framework.auto.page.annotation.field.TableAttr;
import com.jemmy.framework.auto.page.annotation.field.Title;
import com.jemmy.framework.auto.page.type.FieldType;
import com.jemmy.framework.auto.page.type.select.SelectField;
import com.jemmy.framework.component.order.substance.message.OrderMessage;
import com.jemmy.framework.component.statistics.StatisticsAttr;
import com.jemmy.framework.component.statistics.StatisticsCrucial;
import com.jemmy.framework.component.statistics.StatisticsEntity;
import com.jemmy.framework.component.user.User;
import com.jemmy.framework.controller.EntityKey;
import com.jemmy.framework.converter.ConverterList;
import com.jemmy.framework.utils.ClassUtils;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.LazyCollection;
import org.hibernate.annotations.LazyCollectionOption;
import org.springframework.data.annotation.Transient;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Setter
@Getter
@MappedSuperclass
@StatisticsEntity(crucial = { StatisticsCrucial.class, OrderUserCrucial.class })
@EntityListeners(AuditingEntityListener.class)
public class Order<U extends User> extends EntityKey {

    @Title
    @FieldAttr(value = "名称", required = true)
    private String name;

    @FieldAttr(value = "订单号", search = true, required = true)
    @TableAttr(width = 300)
    private String orderNumber;

    @FieldAttr(value = "支付类型", required = true)
    @SelectField(fixed = { "在线支付", "积分支付" })
    private int paymentType = 0;

    @FieldAttr("支付平台")
    private PaymentPlatform paymentPlatform;

    @FieldAttr(value = "支付平台订单号", search = true)
    @TableAttr(width = 300)
    private String platformNumber;

    @WebFilter
    @FieldAttr(value = "IP", search = true)
    private String ip;

    @TableAttr(sequence = 102)
    @FieldAttr(value = "支付状态", filter = true)
    @SelectField(fixed = { "未支付", "已支付", "已取消", "支付失败", "已退款", "退款处理中", "退款审核中" })
    private Integer paymentStatus = 0;

    @FieldAttr("订单状态")
    @TableAttr(sequence = 101)
    @SelectField(fixed = {"NORMAL:正常", "CONVERT_POINTS:兑换为积分"})
    private String orderStatus = "NORMAL";

    @FieldAttr(type = FieldType.Price, value = "总金额（单位：元）", required = true)
    private Integer totalPrice = 0;

    @TableAttr(sequence = 100)
    @StatisticsAttr(condition = OrderStatisticsCondition.class)
    @FieldAttr(type = FieldType.Price, value = "实际支付金额（单位：元）", required = true)
    private Integer price = 0;

    @FieldAttr("积分")
    private Long point;

    // 用户积分余额，不写入数据库
    @Transient
    @TableAttr(disable = true)
    private Long userPoint = 0L;

    @FieldAttr(value = "用户", search = true)
    @WebFilter
    @ManyToOne
    private U user;

    @FieldAttr("推广员")
    @ManyToOne
    private U promoteUser;

    @WebFilter
    @TableAttr(disable = true)
    private String sign;

    @TableAttr(disable = true)
    private String refundNumber;

    @TableAttr(disable = true)
    private String token;

    @FieldAttr("支付时间")
    @TableAttr(width = 210)
    @CreateAttr(disable = true)
    @JsonFormat(pattern="yyyy-MM-dd HH:mm:ss")
    private Date paymentDate;

    @FieldAttr(value = "分账", modify = false)
    @TableAttr(disable = true)
    @CreateAttr(disable = true)
    private boolean sharing = false;

    @TableAttr(disable = true)
    @FieldAttr("订单消息")
    @OneToMany
    @LazyCollection(LazyCollectionOption.FALSE)
    protected List<OrderMessage> messages = new ArrayList<>();

    @FieldAttr(value = "额外价格", modify = false)
    @TableAttr(disable = true)
    @Convert(converter = ConverterList.class)
    private List<OrderExtraPrice> extraPrices;

    public Long getUserPoint() {
        return ClassUtils.isExist(user) ? user.getPoints() : 0L;
    }

    public void addMessage(OrderMessage message) {
        messages.add(message);
    }

    public void addExtraPrice(OrderExtraPrice extraPrice) {
        if (extraPrices == null) {
            extraPrices = new ArrayList<>();
        }
        extraPrices.add(extraPrice);
    }

    public String getFullPrice() {
        // 转换为 BigDecimal
        BigDecimal fen = new BigDecimal(price);
        // 除以 100，保留两位小数并四舍五入
        BigDecimal yuan = fen.divide(new BigDecimal("100"), 2, RoundingMode.HALF_UP);

        return "￥" + yuan;
    }
}
