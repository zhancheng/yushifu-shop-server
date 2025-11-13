package com.jemmy.framework.component.order.substance.info;

import com.jemmy.framework.annotation.EntityAttr;
import com.jemmy.framework.component.order.substance.SubstanceOrderController;
import com.jemmy.framework.exception.ResultException;
import com.jemmy.framework.utils.StringUtils;
import com.jemmy.framework.utils.result.Result;

import java.util.*;

public class OrderInfoController {

    private static final Map<String, OrderInfo> infos = new HashMap<>();

    public static void add(SubstanceOrderController<?,?, ?> controller) {
        OrderInfo info = new OrderInfo();

        Class<?> clazz = controller.getEntity();

        EntityAttr entityAttr = clazz.getAnnotation(EntityAttr.class);

        info.setTitle(StringUtils.defaults(entityAttr != null ? entityAttr.value() : "", clazz.getSimpleName()));
        info.setName(controller.getEntity().getSimpleName());
        info.setController(controller);

        infos.put(UUID.randomUUID().toString(), info);
    }

    public static OrderInfo get(String id) {
        if (!infos.containsKey(id)) {
            throw new ResultException(Result.HTTP400("There is no info for the id"));
        }
        return infos.get(id);
    }

    public static List<Map<String, String>> getOptions() {
        List<Map<String, String>> res = new ArrayList<>();

        infos.forEach((k, v) -> {
            Map<String, String> item = new HashMap<>();

            item.put("id", k);
            item.put("title", v.getTitle());

            res.add(item);
        });

        return res;
    }

}
