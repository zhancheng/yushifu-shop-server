package com.jemmy.framework.component.order.virtual;

import com.jemmy.framework.component.order.OrderRepository;
import com.jemmy.framework.component.user.User;
import org.springframework.data.repository.NoRepositoryBean;

@NoRepositoryBean
public interface VirtualOrderRepository<E extends VirtualOrder<U>, U extends User> extends OrderRepository<E, U> {
}
