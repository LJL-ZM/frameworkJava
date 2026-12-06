package com.bea.beamstemplateservice.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

/**
 * 线程池测试服务
 *
 * @author bea
 */
@Service
@Slf4j
public class TestThreadPoolService {

    /**
     * 测试线程池异步执行
     */
    @Async
    public void info() {
        log.info("service thread-name :{}", Thread.currentThread().getName());
    }
}
