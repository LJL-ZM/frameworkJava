package com.bea.beamstemplateservice.test;

import com.bea.beacommondomain.domain.R;
import com.bea.beacommonredis.service.RedisService;
import com.bea.beamstemplateservice.domain.RedisTestUser;
import com.fasterxml.jackson.core.type.TypeReference;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Redis Hash 操作测试接口
 *
 * @author bea
 */
@RestController
@RequestMapping("/test/redis/hash")
public class TestRedisHashController {

    @Autowired
    private RedisService redisService;

    /**
     * 测试 1：缓存整个 Map，读回
     * GET /test/redis/hash/setAndGetMap
     */
    @GetMapping("/setAndGetMap")
    public R<Map<String, RedisTestUser>> setAndGetMap() {
        String key = "test:redis:hash:users";
        redisService.deleteObject(key);

        Map<String, RedisTestUser> map = new LinkedHashMap<>();
        map.put("u1", buildUser(1L, "张三", 20));
        map.put("u2", buildUser(2L, "李四", 21));
        map.put("u3", buildUser(3L, "王五", 22));

        redisService.setCacheMap(key, map);
        Map<String, RedisTestUser> result = redisService.getCacheMap(key, new TypeReference<Map<String, RedisTestUser>>() {});
        return R.ok(result);
    }

    /**
     * 测试 2：存入单个 field，再获取单个 field
     * GET /test/redis/hash/setAndGetValue
     */
    @GetMapping("/setAndGetValue")
    public R<RedisTestUser> setAndGetValue() {
        String key = "test:redis:hash:user";
        redisService.deleteObject(key);

        redisService.setCacheMapValue(key, "u1", buildUser(1L, "张三", 20));
        RedisTestUser result = redisService.getCacheMapValue(key, "u1");
        return R.ok(result);
    }

    /**
     * 测试 3：批量获取多个 field
     * GET /test/redis/hash/multiGet
     */
    @GetMapping("/multiGet")
    public R<List<RedisTestUser>> multiGet() {
        String key = "test:redis:hash:users";
        redisService.deleteObject(key);

        redisService.setCacheMapValue(key, "u1", buildUser(1L, "张三", 20));
        redisService.setCacheMapValue(key, "u2", buildUser(2L, "李四", 21));
        redisService.setCacheMapValue(key, "u3", buildUser(3L, "王五", 22));

        // 批量获取 u1、u3
        List<RedisTestUser> result = redisService.getMultiCacheMapValue(key,
                Arrays.asList("u1", "u3"),
                new TypeReference<List<RedisTestUser>>() {});
        return R.ok(result);
    }

    /**
     * 测试 4：删除某个 field 后读回整个 map
     * GET /test/redis/hash/deleteValue
     */
    @GetMapping("/deleteValue")
    public R<Map<String, RedisTestUser>> deleteValue() {
        String key = "test:redis:hash:users";
        redisService.deleteObject(key);

        redisService.setCacheMapValue(key, "u1", buildUser(1L, "张三", 20));
        redisService.setCacheMapValue(key, "u2", buildUser(2L, "李四", 21));

        // 删除 u1
        redisService.deleteCacheMapValue(key, "u1");

        Map<String, RedisTestUser> result = redisService.getCacheMap(key, new TypeReference<Map<String, RedisTestUser>>() {});
        return R.ok(result);
    }

    private RedisTestUser buildUser(Long id, String name, Integer age) {
        RedisTestUser user = new RedisTestUser();
        user.setId(id);
        user.setName(name);
        user.setAge(age);
        return user;
    }
}
