package com.bea.beamstemplateservice.test;

import com.bea.beacommondomain.domain.R;
import com.bea.beacommonredis.service.RedisService;
import com.bea.beamstemplateservice.domain.RedisTestUser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.concurrent.TimeUnit;

/**
 * Redis String 操作测试接口
 *
 * @author bea
 */
@RestController
@RequestMapping("/test/redis")
public class TestRedisController {

    @Autowired
    private RedisService redisService;

    /**
     * 测试 1：缓存对象（无过期时间），再读取
     * GET /test/redis/setAndGet
     */
    @GetMapping("/setAndGet")
    public R<RedisTestUser> setAndGet() {
        String key = "test:redis:user";
        RedisTestUser user = new RedisTestUser();
        user.setId(1L);
        user.setName("张三");
        user.setAge(20);

        redisService.setCacheObject(key, user);
        RedisTestUser result = redisService.getCacheObject(key, RedisTestUser.class);
        return R.ok(result);
    }

    /**
     * 测试 2：缓存对象并设置过期时间，判断 key 是否存在
     * GET /test/redis/setWithExpire
     */
    @GetMapping("/setWithExpire")
    public R<Boolean> setWithExpire() {
        String key = "test:redis:temp";
        redisService.setCacheObject(key, "临时数据", 60L, TimeUnit.SECONDS);
        Boolean exists = redisService.hasKey(key);
        return R.ok(exists);
    }

    /**
     * 测试 3：简单字符串读写
     * GET /test/redis/string?value=hello
     */
    @GetMapping("/string")
    public R<String> string(@RequestParam(defaultValue = "hello") String value) {
        String key = "test:redis:string";
        redisService.setCacheObject(key, value, 30L, TimeUnit.SECONDS);
        String result = redisService.getCacheObject(key, String.class);
        return R.ok(result);
    }

    /**
     * 测试 4：删除 key
     * GET /test/redis/delete
     */
    @GetMapping("/delete")
    public R<Boolean> delete() {
        String key = "test:redis:user";
        return R.ok(redisService.deleteObject(key));
    }
}
