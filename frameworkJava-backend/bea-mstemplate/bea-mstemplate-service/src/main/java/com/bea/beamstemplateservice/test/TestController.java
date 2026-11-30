package com.bea.beamstemplateservice.test;

import com.bea.beacommondomain.domain.R;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Slf4j
@RequestMapping("/test")
public class  TestController {
    // /test/info
    @GetMapping("/info")
    public void info() {
        log.info("接口调用测试");
    }

    // /test/ok  测试 R.ok() 不带数据
    @GetMapping("/ok")
    public R<Void> ok() {
        return R.ok();
    }

    // /test/okData  测试 R.ok(data) 带数据
    @GetMapping("/okData")
    public R<String> okData() {
        return R.ok("测试数据");
    }

    // /test/error  触发运行时异常，测试全局异常处理
    @GetMapping("/error")
    public R<Void> error() {
        throw new RuntimeException("测试运行时异常");
    }

    // /test/para  参数类型不匹配：调用 /test/para?id=abc 触发
    @GetMapping("/para")
    public R<Integer> para(int id) {
        return R.ok(id);
    }
}
