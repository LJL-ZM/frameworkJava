package com.bea.beamstemplateservice.test;

import com.bea.beacommondomain.domain.R;
import com.bea.beacommonredis.service.RedisService;
import com.bea.beamstemplateservice.domain.RedisTestUser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Arrays;
import java.util.List;

/**
 * Redis List 操作测试接口
 *
 * @author bea
 */
@RestController
@RequestMapping("/test/redis/list")
public class TestRedisListController {

    @Autowired
    private RedisService redisService;

    /**
     * 测试 1：缓存整个 List 并读回
     * GET /test/redis/list/setAndGetAll
     */
    @GetMapping("/setAndGetAll")
    public R<List<RedisTestUser>> setAndGetAll() {
        String key = "test:redis:list:users";
        redisService.deleteObject(key);

        RedisTestUser u1 = buildUser(1L, "张三", 20);
        RedisTestUser u2 = buildUser(2L, "李四", 21);
        RedisTestUser u3 = buildUser(3L, "王五", 22);

        redisService.setCacheList(key, Arrays.asList(u1, u2, u3));
        List<RedisTestUser> result = redisService.getCacheList(key, RedisTestUser.class);
        return R.ok(result);
    }

    /**
     * 测试 2：头插 + 尾插，然后读回全部（验证顺序）
     * GET /test/redis/list/push
     */
    @GetMapping("/push")
    public R<List<RedisTestUser>> push() {
        String key = "test:redis:list:push";
        redisService.deleteObject(key);

        // 尾插两个
        redisService.rightPushForList(key, buildUser(1L, "张三", 20));
        redisService.rightPushForList(key, buildUser(2L, "李四", 21));
        // 头插一个，最终顺序应该是 [王五, 张三, 李四]
        redisService.leftPushForList(key, buildUser(3L, "王五", 22));

        List<RedisTestUser> result = redisService.getCacheList(key, RedisTestUser.class);
        return R.ok(result);
    }

    /**
     * 测试 3：头删 + 尾删，返回剩余列表
     * GET /test/redis/list/pop
     */
    @GetMapping("/pop")
    public R<List<RedisTestUser>> pop() {
        String key = "test:redis:list:pop";
        redisService.deleteObject(key);

        redisService.rightPushForList(key, buildUser(1L, "张三", 20));
        redisService.rightPushForList(key, buildUser(2L, "李四", 21));
        redisService.rightPushForList(key, buildUser(3L, "王五", 22));

        // 头删（删张三）、尾删（删王五），剩 [李四]
        redisService.leftPopForList(key);
        redisService.rightPopForList(key);

        List<RedisTestUser> result = redisService.getCacheList(key, RedisTestUser.class);
        return R.ok(result);
    }

    /**
     * 测试 4：修改指定下标元素
     * GET /test/redis/list/setIndex
     */
    @GetMapping("/setIndex")
    public R<List<RedisTestUser>> setIndex() {
        String key = "test:redis:list:index";
        redisService.deleteObject(key);

        redisService.rightPushForList(key, buildUser(1L, "张三", 20));
        redisService.rightPushForList(key, buildUser(2L, "李四", 21));
        // 把下标 0 的元素改成赵六
        redisService.setElementAtIndex(key, 0, buildUser(9L, "赵六", 30));

        List<RedisTestUser> result = redisService.getCacheList(key, RedisTestUser.class);
        return R.ok(result);
    }

    /**
     * 测试 5：移除指定元素（默认移除第一个匹配）
     * GET /test/redis/list/remove
     */
    @GetMapping("/remove")
    public R<List<RedisTestUser>> remove() {
        String key = "test:redis:list:remove";
        redisService.deleteObject(key);

        RedisTestUser target = buildUser(2L, "李四", 21);
        redisService.rightPushForList(key, buildUser(1L, "张三", 20));
        redisService.rightPushForList(key, target);
        redisService.rightPushForList(key, buildUser(3L, "王五", 22));

        // 移除第一个匹配的元素（李四）
        redisService.removeForList(key, target);

        List<RedisTestUser> result = redisService.getCacheList(key, RedisTestUser.class);
        return R.ok(result);
    }

    /**
     * 测试 6：清空整个 List
     * GET /test/redis/list/clear
     */
    @GetMapping("/clear")
    public R<List<RedisTestUser>> clear() {
        String key = "test:redis:list:clear";
        redisService.deleteObject(key);

        redisService.rightPushForList(key, buildUser(1L, "张三", 20));
        redisService.rightPushForList(key, buildUser(2L, "李四", 21));
        redisService.rightPushForList(key, buildUser(3L, "王五", 22));

        // 清空
        redisService.removeForAllList(key);

        List<RedisTestUser> result = redisService.getCacheList(key, RedisTestUser.class);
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
