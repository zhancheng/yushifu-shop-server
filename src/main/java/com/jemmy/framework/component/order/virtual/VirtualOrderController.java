package com.jemmy.framework.component.order.virtual;

import com.jemmy.framework.component.order.OrderController;
import com.jemmy.framework.component.user.User;

public class VirtualOrderController<E extends VirtualOrder<U>, R extends VirtualOrderRepository<E, U>, U extends User> extends OrderController<E, R, U> {

    public VirtualOrderController(String prefix) {
        super(prefix);
    }

}
