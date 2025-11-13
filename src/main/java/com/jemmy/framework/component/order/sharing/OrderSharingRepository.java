package com.jemmy.framework.component.order.sharing;

import com.jemmy.framework.controller.JpaRepository;

public interface OrderSharingRepository extends JpaRepository<OrderSharing> {

    OrderSharing findByEntityAndOrderId(String entity, String orderId);

}
