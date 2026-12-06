package com.bea.beamstemplateservice.test;

import com.bea.beamstemplateservice.service.TestThreadPoolService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 线程池测试接口
 *
 * @author bea
 */
@RestController
@RequestMapping("/test/thread")
@Slf4j
public class TestThreadPoolController {

    @Autowired
    private TestThreadPoolService testThreadPoolService;

    @GetMapping("/info")
    public void info() {
        log.info("controller thread-name :{}", Thread.currentThread().getName());
        testThreadPoolService.info();
    }
}
