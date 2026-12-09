package com.bea.beacommonredis.service;

import com.bea.beacommoncore.utils.JsonUtil;
import com.fasterxml.jackson.core.type.TypeReference;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.HashOperations;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.TimeUnit;

/**
 * redis 操作工具类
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
     * 获取有效时间
     *
     * @param key Redis 键
     * @return 有效时间（秒）
     */
    public long getExpire(final String key) {
        return redisTemplate.getExpire(key);
    }

    /**
     * 根据提供的键模式查找 Redis 中匹配的键
     *
     * @param pattern 要查找的键的模式
     * @return 键列表
     */
    public Collection<String> keys(final String pattern) {
        return redisTemplate.keys(pattern);
    }

    /**
     * 重命名 key
     *
     * @param oldKey 原来 key
     * @param newKey 新 key
     */
    public void renameKey(String oldKey, String newKey) {
        redisTemplate.rename(oldKey, newKey);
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

    //************************ 操作 List 结构 ***************************

    /**
     * 缓存 List 数据
     *
     * @param key      缓存的键值
     * @param dataList 待缓存的 List 数据
     * @param <T>      对象类型
     * @return 添加元素后 Redis 列表的长度
     */
    public <T> long setCacheList(final String key, final List<T> dataList) {
        Long count = redisTemplate.opsForList().rightPushAll(key, dataList);
        return count == null ? 0 : count;
    }

    /**
     * 从 List 结构左侧插入数据（头插、入队）
     *
     * @param key   key
     * @param value 缓存的对象
     * @param <T>   值类型
     */
    public <T> void leftPushForList(String key, final T value) {
        redisTemplate.opsForList().leftPush(key, value);
    }

    /**
     * 从 List 结构右侧插入数据（尾插、插入单个数据）
     *
     * @param key   key
     * @param value 缓存的对象
     * @param <T>   值类型
     */
    public <T> void rightPushForList(String key, final T value) {
        redisTemplate.opsForList().rightPush(key, value);
    }

    /**
     * 删除左侧第一个数据（头删）
     *
     * @param key key
     */
    public void leftPopForList(String key) {
        redisTemplate.opsForList().leftPop(key);
    }

    /**
     * 删除右侧第一个数据（尾删）
     *
     * @param key key
     */
    public void rightPopForList(String key) {
        redisTemplate.opsForList().rightPop(key);
    }

    /**
     * 移除 List 第一个匹配的元素
     *
     * @param key   key
     * @param value 值
     * @param <T>   值类型
     */
    public <T> void removeForList(final String key, T value) {
        redisTemplate.opsForList().remove(key, 1L, value);
    }

    /**
     * 移除 List 中匹配的所有列表元素
     *
     * @param key   key
     * @param value 值
     * @param <T>   值类型
     */
    public <T> void removeAllForList(final String key, T value) {
        redisTemplate.opsForList().remove(key, 0, value);
    }

    /**
     * 移除 key 下的所有列表元素
     *
     * @param key key
     */
    public void removeForAllList(final String key) {
        redisTemplate.opsForList().trim(key, -1, 0);
    }

    /**
     * 修改指定下标数据
     *
     * @param key      key
     * @param index    下标
     * @param newValue 修改后新值
     * @param <T>      值类型
     */
    public <T> void setElementAtIndex(final String key, int index, T newValue) {
        redisTemplate.opsForList().set(key, index, newValue);
    }

    /**
     * 获得缓存的 list 对象
     *
     * @param key   key 缓存的键值
     * @param clazz 对象的类
     * @param <T>   对象类型
     * @return 列表
     */
    public <T> List<T> getCacheList(final String key, Class<T> clazz) {
        List list = redisTemplate.opsForList().range(key, 0, -1);
        return JsonUtil.string2List(JsonUtil.obj2String(list), clazz);
    }

    /**
     * 获得缓存的 list 对象（支持复杂的泛型嵌套）
     *
     * @param key           key 信息
     * @param typeReference 类型模板
     * @param <T>           对象类型
     * @return list 对象
     */
    public <T> List<T> getCacheList(final String key, TypeReference<List<T>> typeReference) {
        List list = redisTemplate.opsForList().range(key, 0, -1);
        return JsonUtil.string2Obj(JsonUtil.obj2String(list), typeReference);
    }

    /**
     * 根据范围获取 List
     *
     * @param key   key
     * @param start 开始位置
     * @param end   结束位置
     * @param clazz 类信息
     * @param <T>   类型
     * @return List 列表
     */
    public <T> List<T> getCacheListByRange(final String key, long start, long end, Class<T> clazz) {
        List range = redisTemplate.opsForList().range(key, start, end);
        return JsonUtil.string2List(JsonUtil.obj2String(range), clazz);
    }

    /**
     * 根据范围获取 List（支持复杂的泛型嵌套）
     *
     * @param key           key
     * @param start         开始
     * @param end           结束
     * @param typeReference 类型模板
     * @param <T>           类型信息
     * @return list 列表
     */
    public <T> List<T> getCacheListByRange(final String key, long start, long end, TypeReference<List<T>> typeReference) {
        List range = redisTemplate.opsForList().range(key, start, end);
        return JsonUtil.string2Obj(JsonUtil.obj2String(range), typeReference);
    }

    /**
     * 获取指定列表长度
     *
     * @param key key 信息
     * @return 列表长度
     */
    public long getCacheListSize(final String key) {
        Long size = redisTemplate.opsForList().size(key);
        return size == null ? 0L : size;
    }

    //************************ 操作 Set 类型 ***************************

    /**
     * set 添加元素（批量添加或添加单个元素）
     *
     * @param key    key
     * @param member 元素信息
     */
    public void addMember(final String key, Object... member) {
        redisTemplate.opsForSet().add(key, member);
    }

    /**
     * 删除元素
     *
     * @param key    key
     * @param member 元素信息
     */
    public void deleteMember(final String key, Object... member) {
        redisTemplate.opsForSet().remove(key, member);
    }

    /**
     * 获取 set 数据（支持复杂的泛型嵌套）
     *
     * @param key           key
     * @param typeReference 类型模板
     * @param <T>           类型信息
     * @return set 数据
     */
    public <T> Set<T> getCacheSet(final String key, TypeReference<Set<T>> typeReference) {
        Set data = redisTemplate.opsForSet().members(key);
        return JsonUtil.string2Obj(JsonUtil.obj2String(data), typeReference);
    }

    //************************ 操作 ZSet 类型 ***************************

    /**
     * 添加元素
     *
     * @param key   key
     * @param value 值
     * @param seqNo 分数
     */
    public void addMemberZSet(String key, Object value, double seqNo) {
        redisTemplate.opsForZSet().add(key, value, seqNo);
    }

    /**
     * 删除元素
     *
     * @param key   key
     * @param value 值
     */
    public void delMemberZSet(String key, Object value) {
        redisTemplate.opsForZSet().remove(key, value);
    }

    /**
     * 根据排序分值删除
     *
     * @param key      key
     * @param minScore 最小分
     * @param maxScore 最大分
     */
    public void removeZSetByScore(final String key, double minScore, double maxScore) {
        redisTemplate.opsForZSet().removeRangeByScore(key, minScore, maxScore);
    }

    /**
     * 获取有序集合数据（支持复杂的泛型嵌套）
     *
     * @param key           key 信息
     * @param typeReference 类型模板
     * @param <T>           对象类型
     * @return 有序集合
     */
    public <T> Set<T> getCacheZSet(final String key, TypeReference<LinkedHashSet<T>> typeReference) {
        Set data = redisTemplate.opsForZSet().range(key, 0, -1);
        return JsonUtil.string2Obj(JsonUtil.obj2String(data), typeReference);
    }

    /**
     * 降序获取有序集合（支持复杂的泛型嵌套）
     *
     * @param key           key 信息
     * @param typeReference 类型模板
     * @param <T>           对象类型信息
     * @return 降序的有序集合
     */
    public <T> Set<T> getCacheZSetDesc(final String key, TypeReference<LinkedHashSet<T>> typeReference) {
        Set data = redisTemplate.opsForZSet().reverseRange(key, 0, -1);
        return JsonUtil.string2Obj(JsonUtil.obj2String(data), typeReference);
    }

    //************************ 操作 Hash 类型 ***************************

    /**
     * 缓存 Map 数据
     *
     * @param key     key
     * @param dataMap map
     * @param <T>     对象类型
     */
    public <T> void setCacheMap(final String key, final Map<String, T> dataMap) {
        if (dataMap != null) {
            redisTemplate.opsForHash().putAll(key, dataMap);
        }
    }

    /**
     * 往 Hash 中存入单个数据
     *
     * @param key   Redis 键
     * @param hKey  Hash 键
     * @param value 值
     * @param <T>   对象类型
     */
    public <T> void setCacheMapValue(final String key, final String hKey, final T value) {
        redisTemplate.opsForHash().put(key, hKey, value);
    }

    /**
     * 删除 Hash 中的某条数据
     *
     * @param key  Redis 键
     * @param hKey Hash 键
     * @return 是否成功
     */
    public boolean deleteCacheMapValue(final String key, final String hKey) {
        return redisTemplate.opsForHash().delete(key, hKey) > 0;
    }

    /**
     * 获取缓存的 map 数据（支持复杂的泛型嵌套）
     *
     * @param key           key
     * @param typeReference 类型模板
     * @param <T>           对象类型
     * @return hash 对应的 map
     */
    public <T> Map<String, T> getCacheMap(final String key, TypeReference<Map<String, T>> typeReference) {
        Map data = redisTemplate.opsForHash().entries(key);
        return JsonUtil.string2Obj(JsonUtil.obj2String(data), typeReference);
    }

    /**
     * 获取 Hash 中的单个数据
     *
     * @param key  Redis 键
     * @param hKey Hash 键
     * @param <T>  对象类型
     * @return Hash 中的对象
     */
    public <T> T getCacheMapValue(final String key, final String hKey) {
        HashOperations<String, String, T> opsForHash = redisTemplate.opsForHash();
        return opsForHash.get(key, hKey);
    }

    /**
     * 获取 Hash 中的多个数据
     *
     * @param key           Redis 键
     * @param hKeys         Hash 键集合
     * @param typeReference 对象模板
     * @param <T>           对象类型
     * @return 获取的多个数据的集合
     */
    public <T> List<T> getMultiCacheMapValue(final String key, final Collection<Object> hKeys, TypeReference<List<T>> typeReference) {
        List data = redisTemplate.opsForHash().multiGet(key, hKeys);
        return JsonUtil.string2Obj(JsonUtil.obj2String(data), typeReference);
    }
}
