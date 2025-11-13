package com.jemmy.framework.component.order.substance.admin;

import com.jemmy.config.RequestPath;
import com.jemmy.framework.auto.api.annotation.AutoAPI;
import com.jemmy.framework.auto.api.annotation.Get;
import com.jemmy.framework.auto.api.annotation.Post;
import com.jemmy.framework.auto.param.AutoParam;
import com.jemmy.framework.component.order.substance.SubstanceOrder;
import com.jemmy.framework.component.order.substance.SubstanceOrderController;
import com.jemmy.framework.component.order.substance.info.OrderInfo;
import com.jemmy.framework.component.order.substance.info.OrderInfoController;
import com.jemmy.framework.object.Filter;
import com.jemmy.framework.utils.result.Result;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

import java.util.Collections;
import java.util.List;
import java.util.Map;

@AutoAPI("SubstanceOrder")
public class SubstanceOrderAdmin {

    @Get(path = RequestPath.ADMIN)
    public Result<List<Map<String, String>>> findAllInfo() {
        return Result.HTTP200(OrderInfoController.getOptions());
    }

    @Post(path = RequestPath.ADMIN)
    public Result<?> findAllByType(@AutoParam String entity, @AutoParam Integer page, @AutoParam(required = false, defaults = "10") Integer pageSize, @AutoParam(required = false) List<Filter> filter) {
        OrderInfo info = OrderInfoController.get(entity);
        return info.getController().controller.findAllByFilterToPage(page, pageSize, filter);
    }

    @Post(path = RequestPath.ADMIN)
    public Result<?> accepted(@AutoParam String uuid, @AutoParam String entity) {
        OrderInfo info = OrderInfoController.get(entity);
        SubstanceOrder<?> order = info.getController().controller.findByUuid(uuid).get();

        if (!order.getTransportStatus().equals("WAITING_ACCEPT")) {
            return Result.HTTP400("The current order has been accepted");
        }

        // 当订单配送途径为自提时，修改状态为待取货，否则为待配送
        order.changeTransportStatus(order.getPathway().equals(3) ? "WAITING_GET" : "WAITING_DELIVERED");

        order.save();

        return Result.HTTP200();
    }
}
