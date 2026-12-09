package com.bea.beamstemplateservice.test;

import com.bea.beacommondomain.domain.R;
import com.bea.beacommonredis.service.RedisService;
import com.bea.beamstemplateservice.domain.RedisTestUser;
import com.fasterxml.jackson.core.type.TypeReference;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashSet;
import java.util.Set;

/**
 * Redis ZSet 操作测试接口
 *
 * @author bea
 */
@RestController
@RequestMapping("/test/redis/zset")
public class TestRedisZSetController {

    @Autowired
    private RedisService redisService;

    /**
     * 测试 1：添加带分数的元素，升序获取
     * GET /test/redis/zset/asc
     */
    @GetMapping("/asc")
    public R<Set<RedisTestUser>> asc() {
        String key = "test:redis:zset:users";
        redisService.deleteObject(key);

        // 分数代表年龄，添加后升序应返回：张三(20) -> 李四(21) -> 王五(22)
        redisService.addMemberZSet(key, buildUser(1L, "张三", 20), 20);
        redisService.addMemberZSet(key, buildUser(2L, "李四", 21), 21);
        redisService.addMemberZSet(key, buildUser(3L, "王五", 22), 22);

        Set<RedisTestUser> result = redisService.getCacheZSet(key, new TypeReference<LinkedHashSet<RedisTestUser>>() {});
        return R.ok(result);
    }

    /**
     * 测试 2：降序获取
     * GET /test/redis/zset/desc
     */
    @GetMapping("/desc")
    public R<Set<RedisTestUser>> desc() {
        String key = "test:redis:zset:users";
        redisService.deleteObject(key);

        redisService.addMemberZSet(key, buildUser(1L, "张三", 20), 20);
        redisService.addMemberZSet(key, buildUser(2L, "李四", 21), 21);
        redisService.addMemberZSet(key, buildUser(3L, "王五", 22), 22);

        // 降序应返回：王五 -> 李四 -> 张三
        Set<RedisTestUser> result = redisService.getCacheZSetDesc(key, new TypeReference<LinkedHashSet<RedisTestUser>>() {});
        return R.ok(result);
    }

    /**
     * 测试 3：删除指定元素
     * GET /test/redis/zset/deleteMember
     */
    @GetMapping("/deleteMember")
    public R<Set<RedisTestUser>> deleteMember() {
        String key = "test:redis:zset:users";
        redisService.deleteObject(key);

        RedisTestUser u1 = buildUser(1L, "张三", 20);
        RedisTestUser u2 = buildUser(2L, "李四", 21);
        redisService.addMemberZSet(key, u1, 20);
        redisService.addMemberZSet(key, u2, 21);

        // 删除张三
        redisService.delMemberZSet(key, u1);

        Set<RedisTestUser> result = redisService.getCacheZSet(key, new TypeReference<LinkedHashSet<RedisTestUser>>() {});
        return R.ok(result);
    }

    /**
     * 测试 4：按分数范围删除
     * GET /test/redis/zset/removeByScore
     */
    @GetMapping("/removeByScore")
    public R<Set<RedisTestUser>> removeByScore() {
        String key = "test:redis:zset:users";
        redisService.deleteObject(key);

        redisService.addMemberZSet(key, buildUser(1L, "张三", 20), 20);
        redisService.addMemberZSet(key, buildUser(2L, "李四", 21), 21);
        redisService.addMemberZSet(key, buildUser(3L, "王五", 22), 22);

        // 删除分数在 [20, 21] 范围内的元素（张三、李四），应剩王五
        redisService.removeZSetByScore(key, 20, 21);

        Set<RedisTestUser> result = redisService.getCacheZSet(key, new TypeReference<LinkedHashSet<RedisTestUser>>() {});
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
