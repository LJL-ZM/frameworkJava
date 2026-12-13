package com.bea.beamstemplateservice.test;

import com.bea.beacommoncache.utils.CacheUtil;
import com.bea.beacommonredis.service.RedisService;
import com.bea.beamstemplateservice.domain.RedisTestUser;
import com.fasterxml.jackson.core.type.TypeReference;
import com.github.benmanes.caffeine.cache.Cache;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.concurrent.TimeUnit;

/**
 * 两级缓存（Caffeine + Redis）测试接口
 *
 * @author bea
 */
@RestController
@RequestMapping("/test/cache")
public class TestCacheController {

    @Autowired
    private RedisService redisService;

    @Autowired
    private Cache<String, Object> caffeineCache;

    /**
     * 测试 1：写入两级缓存，再读取（第一次读 Redis，之后读本地缓存）
     * GET /test/cache/setAndGet
     */
    @GetMapping("/setAndGet")
    public String setAndGet() {
        String key = "test:cache:user";
        RedisTestUser user = new RedisTestUser();
        user.setId(1L);
        user.setName("张三");
        user.setAge(20);

        // 写入两级缓存（同时写 Redis + 本地缓存）
        CacheUtil.setL2Cache(redisService, key, user, caffeineCache, 60L, TimeUnit.SECONDS);

        // 第一次读（若本地缓存已被写入，直接命中本地）
        RedisTestUser r1 = CacheUtil.getL2Cache(redisService, key,
                new TypeReference<RedisTestUser>() {}, caffeineCache);

        return "第一次读取: " + json(r1) + "\n";
    }

    /**
     * 测试 2：验证本地缓存命中（连续读取，第二次应走本地缓存，日志打印"读取本地缓存信息"）
     * GET /test/cache/hitLocal
     */
    @GetMapping("/hitLocal")
    public String hitLocal() {
        String key = "test:cache:user";
        RedisTestUser user = new RedisTestUser();
        user.setId(2L);
        user.setName("李四");
        user.setAge(21);

        CacheUtil.setL2Cache(redisService, key, user, caffeineCache, 60L, TimeUnit.SECONDS);

        // 连续读两次：第二次应命中本地缓存（观察日志）
        RedisTestUser r1 = CacheUtil.getL2Cache(redisService, key,
                new TypeReference<RedisTestUser>() {}, caffeineCache);
        RedisTestUser r2 = CacheUtil.getL2Cache(redisService, key,
                new TypeReference<RedisTestUser>() {}, caffeineCache);

        return "第一次读取: " + json(r1) + "\n第二次读取: " + json(r2) + "\n";
    }

    /**
     * 测试 3：只写 Redis 不写本地缓存，验证 getL2Cache 会回源 Redis 并回填本地缓存
     * GET /test/cache/backfill
     */
    @GetMapping("/backfill")
    public String backfill() {
        String key = "test:cache:backfill";
        RedisTestUser user = new RedisTestUser();
        user.setId(3L);
        user.setName("王五");
        user.setAge(22);

        // 只写 Redis，不写本地缓存
        redisService.setCacheObject(key, user, 60L, TimeUnit.SECONDS);

        // getL2Cache 会先查本地（miss），再查 Redis（hit），并回填本地缓存
        RedisTestUser result = CacheUtil.getL2Cache(redisService, key,
                new TypeReference<RedisTestUser>() {}, caffeineCache);

        return "读取结果（从 Redis 回源并回填本地）: " + json(result) + "\n";
    }

    private String json(Object obj) {
        if (obj == null) {
            return "null";
        }
        return com.bea.beacommoncore.utils.JsonUtil.obj2String(obj);
    }
}
