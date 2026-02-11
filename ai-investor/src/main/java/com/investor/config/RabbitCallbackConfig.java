package com.investor.config;

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class RabbitCallbackConfig {
    private final RabbitTemplate rabbitTemplate;
    @PostConstruct
    public void init() {
        rabbitTemplate.setConfirmCallback((correlationData, ack, cause) -> {
            if (ack) {
                log.info("消息成功发送到RabbitMQ Exchange");
            } else {
                log.error("消息发送到 Exchange 失败，原因：{}", cause);
            }
        });
        rabbitTemplate.setReturnsCallback((returned) -> {
            log.error("消息无法路由到队列！Exchange: {}, RoutingKey: {}, CloudMsg: {}",
                    returned.getExchange(), returned.getRoutingKey(), returned.getMessage());
        });
    }
}
