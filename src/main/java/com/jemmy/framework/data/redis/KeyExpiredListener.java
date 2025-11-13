package com.jemmy.framework.data.redis;

import com.jemmy.framework.component.json.JemmyJson;
import org.springframework.data.redis.connection.Message;
import org.springframework.data.redis.listener.KeyExpirationEventMessageListener;
import org.springframework.data.redis.listener.RedisMessageListenerContainer;

import java.nio.charset.StandardCharsets;

public class KeyExpiredListener extends KeyExpirationEventMessageListener {

    public KeyExpiredListener(RedisMessageListenerContainer listenerContainer) {
        super(listenerContainer);
    }

    @Override
    public void onMessage(Message message, byte[] pattern) {
        String channel = new String(message.getChannel(), StandardCharsets.UTF_8);
        // 过期的key
        String key = new String(message.getBody(),StandardCharsets.UTF_8);
        System.out.println(JemmyJson.toJSONString(message));
        System.out.println("pattern:" + new String(pattern,StandardCharsets.UTF_8));
        System.out.println("channel:" + channel);
        System.out.println("key:" + key);
    }
}
