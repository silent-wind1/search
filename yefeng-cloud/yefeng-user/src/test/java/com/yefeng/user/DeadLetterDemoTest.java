package com.yefeng.user;

import com.yefeng.common.config.MessageConfig;
import com.yefeng.user.service.impl.UserServiceImpl;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.Declarables;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessagePostProcessor;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class DeadLetterDemoTest {

    @Test
    void declaresABufferQueueThatDeadLettersToTheConsumerQueue() {
        try (AnnotationConfigApplicationContext context = new AnnotationConfigApplicationContext(MessageConfig.class)) {
            var topologyBeans = context.getBeansOfType(Declarables.class).values();
            assertEquals(1, topologyBeans.size());
            Declarables topology = topologyBeans.iterator().next();
            Queue bufferQueue = topology.getDeclarablesByType(Queue.class).stream()
                    .filter(queue -> "demo.delay.queue".equals(queue.getName()))
                    .findFirst().orElseThrow();

            assertEquals("demo.dead.direct", bufferQueue.getArguments().get("x-dead-letter-exchange"));
            assertEquals("demo.dead", bufferQueue.getArguments().get("x-dead-letter-routing-key"));
            assertEquals(1, topology.getDeclarablesByType(Queue.class).size(),
                    "Only the buffer queue is declared here; the consumer annotation declares the dead-letter queue");
            assertTrue(topology.getDeclarablesByType(Binding.class).stream().anyMatch(binding ->
                    "demo.delay.direct".equals(binding.getExchange())
                            && "demo.delay.queue".equals(binding.getDestination())
                            && "demo.delay".equals(binding.getRoutingKey())));
        }
    }

    @Test
    void sendsAStringMessageWithAFiveSecondExpiration() {
        RabbitTemplate rabbitTemplate = mock(RabbitTemplate.class);
        UserServiceImpl service = new UserServiceImpl();
        ReflectionTestUtils.setField(service, "rabbitTemplate", rabbitTemplate);

        service.sendPayOrder();

        ArgumentCaptor<Object> payload = ArgumentCaptor.forClass(Object.class);
        ArgumentCaptor<MessagePostProcessor> postProcessor = ArgumentCaptor.forClass(MessagePostProcessor.class);
        verify(rabbitTemplate).convertAndSend(eq("demo.delay.direct"), eq("demo.delay"),
                payload.capture(), postProcessor.capture());
        assertInstanceOf(String.class, payload.getValue());
        Message message = new MessageConfig().messageConverter()
                .toMessage(payload.getValue(), new MessageProperties());
        message = postProcessor.getValue().postProcessMessage(message);
        assertEquals("5000", message.getMessageProperties().getExpiration());
    }
}
