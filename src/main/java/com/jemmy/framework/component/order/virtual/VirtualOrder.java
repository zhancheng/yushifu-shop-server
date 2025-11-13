package com.jemmy.framework.component.order.virtual;

import com.jemmy.framework.component.order.Order;
import com.jemmy.framework.component.order.OrderUserCrucial;
import com.jemmy.framework.component.statistics.StatisticsCrucial;
import com.jemmy.framework.component.statistics.StatisticsEntity;
import com.jemmy.framework.component.user.User;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.MappedSuperclass;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

/**
 * 虚拟订单
 */
@MappedSuperclass
@StatisticsEntity(crucial = { StatisticsCrucial.class, OrderUserCrucial.class })
@EntityListeners(AuditingEntityListener.class)
public class VirtualOrder<U extends User> extends Order<U> {

}
