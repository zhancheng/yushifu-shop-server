package com.jemmy.framework.component.order.substance.delivery;

import com.jemmy.framework.component.json.JemmyArray;
import com.jemmy.framework.component.json.JemmyJson;
import com.jemmy.framework.registrar.ControllerRegistrar;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class DeliveryCompanyInsert {

    @Async
    public void insert(JemmyArray list) {
        List<DeliveryCompany> deliveryList = new ArrayList<>();
        DeliveryCompanyController controller = ControllerRegistrar.get(DeliveryCompanyController.class);
        List<String> deliveryIdList = controller.findAllDeliveryId();

        for (int i = 0; i < list.size(); i++) {
            JemmyJson item = list.getJemmyJson(i);

            // 存在则跳过
            if (deliveryIdList.contains(item.getString("delivery_id"))) {
                continue;
            }

            deliveryList.add(new DeliveryCompany(item.getString("delivery_id"), item.getString("delivery_name")));
        }

        controller.controller.saveAll(deliveryList);
    }

}
