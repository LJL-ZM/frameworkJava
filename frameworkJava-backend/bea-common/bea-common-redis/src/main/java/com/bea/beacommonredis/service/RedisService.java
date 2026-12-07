package com.bea.beacommonredis.service;

import com.bea.beacommoncore.utils.JsonUtil;
import com.fasterxml.jackson.core.type.TypeReference;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.concurrent.TimeUnit;

/**
 * redis 操作工具类（String 类型操作）
 *
 * @author bea
 */
@SuppressWarnings(value = {"unchecked", "rawtypes"})
@Component
public class RedisService {

    /**
     * redis 操作模板类
     */
    @Autowired
    public RedisTemplate redisTemplate;

    //************************ 基本操作 ***************************

    /**
     * 设置有效时间（时间单位默认秒）
     *
     * @param key     Redis 键
     * @param timeout 超时时间
     * @return true=设置成功；false=设置失败
     */
    public boolean expire(final String key, final long timeout) {
        return expire(key, timeout, TimeUnit.SECONDS);
    }

    /**
     * 设置有效时间（可指定时间单位）
     *
     * @param key     Redis 键
     * @param timeout 超时时间
     * @param unit    时间单位
     * @return true=设置成功；false=设置失败
     */
    public boolean expire(final String key, final long timeout, final TimeUnit unit) {
        return redisTemplate.expire(key, timeout, unit);
    }

    /**
     * 判断 key 是否存在
     *
     * @param key 键
     * @return true=存在；false=不存在
     */
    public Boolean hasKey(String key) {
        return redisTemplate.hasKey(key);
    }

    /**
     * 删除单个数据
     *
     * @param key 缓存的键值
     * @return 是否成功 true=删除成功；false=删除失败
     */
    public boolean deleteObject(final String key) {
        return redisTemplate.delete(key);
    }

    /**
     * 删除多个数据
     *
     * @param collection 多个数据对应的缓存的键值
     * @return 是否删除了对象 true=删除成功；false=删除失败
     */
    public boolean deleteObject(final Collection collection) {
        return redisTemplate.delete(collection) > 0;
    }

    //************************ 操作 String 类型 ***************************

    /**
     * 缓存 String 数据（将数据转为 Json 字符串存入）
     *
     * @param key   缓存的键值
     * @param value 缓存的值
     * @param <T>   对象类型
     */
    public <T> void setCacheObject(final String key, final T value) {
        redisTemplate.opsForValue().set(key, value);
    }

    /**
     * 缓存 String 数据，并设置有效时间（将数据转为 Json 字符串存入）
     *
     * @param key      缓存的键值
     * @param value    缓存的值
     * @param timeout  时间
     * @param timeUnit 时间颗粒度
     * @param <T>      对象类型
     */
    public <T> void setCacheObject(final String key, final T value, final Long timeout, final TimeUnit timeUnit) {
        redisTemplate.opsForValue().set(key, value, timeout, timeUnit);
    }

    /**
     * 缓存 String 数据，如果该键不存在则存储，若已存在则不存储
     *
     * @param key      缓存的键值
     * @param value    缓存的值
     * @param timeout  时间
     * @param timeUnit 时间颗粒度
     * @param <T>      对象类型
     * @return 是否缓存了对象，如果 key 已经存在则返回 false，否则返回 true
     */
    public <T> Boolean setCacheObjectIfAbsent(final String key, final T value, final Long timeout, final TimeUnit timeUnit) {
        return redisTemplate.opsForValue().setIfAbsent(key, value, timeout, timeUnit);
    }

    /**
     * 获得缓存的数据（将缓存的数据反序列化为指定类型返回）
     *
     * @param key   缓存键值
     * @param clazz 对应数据的类
     * @param <T>   对应数据的类型
     * @return 缓存键值对应的数据
     */
    public <T> T getCacheObject(final String key, Class<T> clazz) {
        ValueOperations<String, T> operation = redisTemplate.opsForValue();
        T t = operation.get(key);
        if (t == null) {
            return null;
        }
        return JsonUtil.string2Obj(JsonUtil.obj2String(t), clazz);
    }

    /**
     * 获得缓存的数据（将缓存的数据反序列化为指定类型返回，支持复杂的泛型嵌套）
     *
     * @param key       缓存键值
     * @param reference 类型模板
     * @param <T>       对象类型
     * @return 缓存键值对应的数据
     */
    public <T> T getCacheObject(final String key, TypeReference<T> reference) {
        ValueOperations<String, T> operation = redisTemplate.opsForValue();
        T t = operation.get(key);
        if (t == null) {
            return null;
        }
        return JsonUtil.string2Obj(JsonUtil.obj2String(t), reference);
    }
}
