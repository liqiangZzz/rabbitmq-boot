package com.lq;

import com.lq.config.DelayMQConfig;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessagePostProcessor;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * @program: rabbitmq-boot
 * @pageName com.lq
 * @className DelayPublisher
 * @description: 延时队列生产者
 * @author: liqiang
 * @create: 2023-08-16 11:17
 **/
@SpringBootTest
public class DelayPublisherTest {

    @Autowired
    private RabbitTemplate rabbitTemplate;

    @Test
    public void publish() {
        rabbitTemplate.convertAndSend(DelayMQConfig.DELAYED_EXCHANGE, "delayed.abc", "延时队列", new MessagePostProcessor() {
            @Override
            public Message postProcessMessage(Message message) throws AmqpException {
                message.getMessageProperties().setDelay(3000);
                return message;
            }
        });
    }
}
