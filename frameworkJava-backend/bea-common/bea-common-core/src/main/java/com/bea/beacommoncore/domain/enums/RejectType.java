package com.bea.beacommoncore.domain.enums;

import lombok.Getter;

/**
 * 线程池拒绝策略枚举
 *
 * @author bea
 */
@Getter
public enum RejectType {

    /**
     * AbortPolicy 策略 枚举值：1
     * 默认策略，抛出 RejectedExecutionException 异常
     */
    AbortPolicy(1),

    /**
     * CallerRunsPolicy 策略 枚举值：2
     * 由调用线程（提交任务的线程）直接执行该任务
     */
    CallerRunsPolicy(2),

    /**
     * DiscardOldestPolicy 策略 枚举值：3
     * 丢弃队列中最老的任务，然后重试提交当前任务
     */
    DiscardOldestPolicy(3),

    /**
     * DiscardPolicy 策略 枚举值：4
     * 直接丢弃无法处理的任务，不抛出异常
     */
    DiscardPolicy(4);

    /**
     * 枚举值
     */
    private final Integer value;

    RejectType(Integer value) {
        this.value = value;
    }
}
