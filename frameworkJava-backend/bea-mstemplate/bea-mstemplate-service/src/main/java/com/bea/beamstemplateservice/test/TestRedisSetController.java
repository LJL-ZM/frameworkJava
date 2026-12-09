package com.bea.beamstemplateservice.test;

import com.bea.beacommondomain.domain.R;
import com.bea.beacommonredis.service.RedisService;
import com.bea.beamstemplateservice.domain.RedisTestUser;
import com.fasterxml.jackson.core.type.TypeReference;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Set;

/**
 * Redis Set 操作测试接口
 *
 * @author bea
 */
@RestController
@RequestMapping("/test/redis/set")
public class TestRedisSetController {

    @Autowired
    private RedisService redisService;

    /**
     * 测试 1：添加多个元素，读回（验证元素唯一性）
     * GET /test/redis/set/addAndGet
     */
    @GetMapping("/addAndGet")
    public R<Set<RedisTestUser>> addAndGet() {
        String key = "test:redis:set:users";
        redisService.deleteObject(key);

        RedisTestUser u1 = buildUser(1L, "张三", 20);
        RedisTestUser u2 = buildUser(2L, "李四", 21);
        // 添加三个元素（两个重复的张三只会存一份，因为 set 元素唯一）
        redisService.addMember(key, u1, u2, u1);

        Set<RedisTestUser> result = redisService.getCacheSet(key, new TypeReference<Set<RedisTestUser>>() {});
        return R.ok(result);
    }

    /**
     * 测试 2：删除元素后读回
     * GET /test/redis/set/delete
     */
    @GetMapping("/delete")
    public R<Set<RedisTestUser>> delete() {
        String key = "test:redis:set:users";
        redisService.deleteObject(key);

        RedisTestUser u1 = buildUser(1L, "张三", 20);
        RedisTestUser u2 = buildUser(2L, "李四", 21);
        redisService.addMember(key, u1, u2);

        // 删除张三
        redisService.deleteMember(key, u1);

        Set<RedisTestUser> result = redisService.getCacheSet(key, new TypeReference<Set<RedisTestUser>>() {});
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
