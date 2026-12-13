package com.bea.beamstemplateservice.domain;

import lombok.Data;

/**
 * 消息 DTO
 *
 * @author bea
 */
@Data
public class MessageDTO {

    /**
     * 消息类型
     */
    private String type;

    /**
     * 消息描述
     */
    private String desc;
}
