package com.jemmy.framework.component.order;

import com.jemmy.framework.auto.api.annotation.AutoAPI;
import com.jemmy.framework.auto.api.annotation.Get;
import com.jemmy.framework.auto.api.annotation.WebFilter;
import com.jemmy.framework.auto.param.AutoParam;
import com.jemmy.framework.controller.EntityKey;
import com.jemmy.framework.utils.EntityUtils;
import com.jemmy.framework.utils.StringUtils;
import com.jemmy.framework.utils.result.Result;
import jakarta.persistence.*;

import java.lang.reflect.Field;
import java.util.*;

@AutoAPI("OrderAll")
public class OrderAllController {

    private final EntityManager entityManager;

    public OrderAllController(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    @Get
    public Result<Object> findAllByUser(@AutoParam String source) {
//        User user = UserUtils.getUser();
        List<String> sources = List.of(source.split(","));

        List<String> sql = new ArrayList<>();

        Set<String> fields = new HashSet<>();

        List<Class<? extends Order<?>>> entityList = new ArrayList<>();

        // 获取所有控制器
        Map<String, OrderController<? extends Order<?>, ? extends OrderRepository<?, ?>, ?>> controllerMap = OrderStatisticsController.getOrderControllerMap();

        for (String key : controllerMap.keySet()) {
            var value = controllerMap.get(key);

            if (!sources.contains(value.getEntity().getSimpleName())) continue;

            entityList.add(value.getEntity());
        }

        if (entityList.isEmpty()) return Result.HTTP404();

        // 获取所有字段
        for (Class<? extends Order<?>> entity : entityList) {
            EntityUtils.getFields(entity).forEach(field -> {
                // 过滤掉关联字段
                if (field.isAnnotationPresent(OneToMany.class)
                        || field.isAnnotationPresent(ManyToMany.class)
                        || field.isAnnotationPresent(WebFilter.class)) return;
                // 过滤掉重复字段
                fields.add(getFieldName(field));
            });
        }

        for (Class<? extends Order<?>> entity : entityList) {
            String sub = "a" + entityList.indexOf(entity);
            List<String> coulumn = new ArrayList<>();
            List<Field> fs = EntityUtils.getFields(entity);

            for (String field : fields) {
                Field f = fs.stream().filter(fi -> getFieldName(fi).equals(field)).findFirst().orElse(null);
                if (f != null) {
                    // 判断是否为关联字段
                    if (f.isAnnotationPresent(OneToOne.class)
                            || f.isAnnotationPresent(OneToMany.class)) {
                        coulumn.add(String.format("(select %s from %s where uuid = %s.%s) as %s", getAllFieldSelect(f.getType()), StringUtils.toUnderline(f.getType().getSimpleName()), sub, getFieldName(f), field));
                        continue;
                    }

                    coulumn.add(field);
                } else {
                    coulumn.add("null as " + field);
                }
            }

            sql.add(String.format("select %s from %s %s where user_uuid = '%s'", String.join(",", coulumn), StringUtils.toUnderline(entity.getSimpleName()), sub, "2c9156e68d0bdc97018d0c15b73f0050"));
        }

        System.out.println(String.join(" union ", sql));

        Query query = entityManager.createNativeQuery(String.join(" union ", sql));

        List<?> orders = query.getResultList().stream().map(v -> {
            Map<String, Object> map = new HashMap<>();

            for (int i = 0; i < fields.size(); i++) {
                map.put(fields.toArray(new String[0])[i], ((Object[]) v)[i]);
            }

            return map;
        }).toList();

        return Result.HTTP200(orders);
    }

    private String getFieldName(Field field) {
        Class<?> type = field.getType();
        String name = StringUtils.toUnderline(field.getName());

        if (EntityKey.class.isAssignableFrom(type)) {
            return name + "_uuid";
        }

        return name;
    }

    private String getAllFieldSelect(Class<?> entity) {
        List<String> fields = new ArrayList<>();

        for (Field field : EntityUtils.getFields(entity)) {
            // 过滤掉关联字段
            if (field.isAnnotationPresent(OneToMany.class)
                    || field.isAnnotationPresent(ManyToMany.class)
                    || field.isAnnotationPresent(WebFilter.class)) continue;

            if (field.isAnnotationPresent(OneToOne.class)
                    || field.isAnnotationPresent(ManyToOne.class)) {
                fields.add(String.format("(select %s from %s where uuid = %s) as %s", getAllFieldSelect(field.getType()), StringUtils.toUnderline(field.getType().getSimpleName()), getFieldName(field), getFieldName(field)));
                continue;
            }

            fields.add(getFieldName(field));
        }

        return String.join(",", fields);
    }
}
