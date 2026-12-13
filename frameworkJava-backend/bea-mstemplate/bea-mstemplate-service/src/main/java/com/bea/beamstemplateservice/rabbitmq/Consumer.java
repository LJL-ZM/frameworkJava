package com.bea.beamstemplateservice.rabbitmq;

import com.bea.beamstemplateservice.domain.MessageDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

/**
 * 消息消费者
 *
 * @author bea
 */
@Component
@Slf4j
public class Consumer {

    /**
     * 监听 testQueue 队列
     *
     * @param messageDTO 接收到的消息
     */
    @RabbitListener(queues = "testQueue")
    public void listenerQueue(MessageDTO messageDTO) {
        log.info("收到消息为: {}", messageDTO);
    }
}
