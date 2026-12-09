package com.yefeng.order.listeners;

import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.Exchange;
import org.springframework.amqp.rabbit.annotation.Queue;
import org.springframework.amqp.rabbit.annotation.QueueBinding;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class MQListen {

    // 只消费死信队列，缓冲队列 demo.delay.queue 不设置监听器。
    @RabbitListener(bindings = @QueueBinding(
            value = @Queue(name = "demo.dead.queue", durable = "true"),
            exchange = @Exchange(name = "demo.dead.direct", type = "direct"),
            key = "demo.dead"
    ))
    public void listenDeadQueue(String msg) {
        log.atInfo().log("死信队列收到消息：{}", msg);
    }
}
