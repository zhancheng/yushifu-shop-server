package com.jemmy.framework.component.weixin;

import com.jemmy.framework.component.json.JemmyJson;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class WxNotify {

    @FunctionalInterface
    public interface EventCallback {
        void onEvent(JemmyJson data);
    }

    private static final Map<String, List<EventCallback>> cbs = new HashMap<>();

    public static void on(String event, EventCallback cb) {
        List<EventCallback> list = cbs.computeIfAbsent(event, k -> new java.util.ArrayList<>());
        list.add(cb);
        cbs.put(event, list);
    }

    public static void emit(String event, JemmyJson data) {
        System.out.println("emit " + event);
        List<EventCallback> list = cbs.get(event);
        if (list != null) {
            for (EventCallback cb : list) {
                cb.onEvent(data);
            }
        }
    }
}
