package com.jemmy.framework.component.user;

import java.util.HashMap;
import java.util.Map;

public class UserRegistrar {

    private static final Map<String, UserController<?,?>> map = new HashMap<>();

    public static void add(String entity, UserController<?,?> controller) {
        map.put(entity, controller);
    }

    public static UserController<?,?> get(String entity) {
        if (!map.containsKey(entity)) {
            throw new RuntimeException("UserController not found");
        }

        return map.get(entity);
    }
}
