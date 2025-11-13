package com.jemmy.framework.component.order.substance.message;

import com.jemmy.framework.controller.JpaController;
import com.jemmy.framework.exception.ResultException;
import com.jemmy.framework.utils.result.Result;
import jakarta.transaction.Transactional;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class OrderMessageController extends JpaController<OrderMessage, OrderMessageRepository> {

    @Transactional
    public OrderMessage getOrderMessage(String name) {
        OrderMessageTemp temp;

        try {
            temp = OrderMessageTemp.valueOf(name);
        } catch (Exception ignored) {
            throw new ResultException(Result.HTTP400("No corresponding order message"));
        }

        OrderMessage message = new OrderMessage(temp.getMessage());

        message.save();

        return message;
    }

}
