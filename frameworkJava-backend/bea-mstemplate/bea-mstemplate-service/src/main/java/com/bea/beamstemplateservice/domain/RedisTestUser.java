package com.bea.beamstemplateservice.domain;

import lombok.Data;

/**
 * Redis 测试对象
 *
 * @author bea
 */
@Data
public class RedisTestUser {

    private Long id;

    private String name;

    private Integer age;
}
