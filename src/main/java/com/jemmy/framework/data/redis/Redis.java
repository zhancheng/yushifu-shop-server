package com.jemmy.framework.data.redis;

import com.jemmy.framework.utils.SpringBeanUtils;
import com.jemmy.framework.utils.SystemUtil;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.BoundHashOperations;

import java.util.Set;

public class Redis<T> {

    private BoundHashOperations<String, String, RedisItem<T>> hash;

    public Redis(String table) {
        init(table, SpringBeanUtils.getBean(RedisConnectionFactory.class));
    }

    public Redis(String table, RedisConnectionFactory factory) {
        init(table, factory);
    }

    public T get(String key) {
        RedisItem<T> item = hash.get(key);

        if (item == null) {
            return null;
        }

        Long expire = item.getExpire();

        // 校验过期时间
        if (expire != null && expire + item.getDate() < System.currentTimeMillis()) {
            // 移除过期数据
            hash.delete(key);
            // 返回空
            return null;
        }

        return item.getValue();
    }

    public void put(String key, T value) {
        hash.put(key, new RedisItem<>(value));
    }

    public void put(String key, T value, Long expire) {
        hash.put(key, new RedisItem<>(value, expire));
    }

    public Boolean exists(String key) {
        return hash.hasKey(key);
    }

    public Set<String> keys() {
        return hash.keys();
    }

    /**
     * 删除key
     *
     * @param keys keys
     */
    public void delete(Object... keys) {
        hash.delete(keys);
    }

    public void delete(String key) {
        hash.delete(key);
    }

    private void init(String table, RedisConnectionFactory factory) {
        try {
            if (factory.getConnection().isClosed()) {
                throw new Exception();
            }
        } catch (Exception e) {
            throw new IllegalStateException("Redis 连接不可用，请检查 Redis 配置");
        }
        RedisTemplate<RedisItem<T>> redisTemplate = new RedisTemplate<>(factory);
        this.hash = redisTemplate.boundHashOps(SystemUtil.getApplicationName() + "_" + table);
    }
}
