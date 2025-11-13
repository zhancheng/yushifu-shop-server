package com.jemmy.framework.component.order.substance.delivery;

import com.jemmy.framework.controller.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface DeliveryCompanyRepository extends JpaRepository<DeliveryCompany> {

    @Query("select d.deliveryId from DeliveryCompany d")
    List<String> findAllDeliveryId();

}
