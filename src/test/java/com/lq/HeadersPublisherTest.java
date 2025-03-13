package com.lq;

import com.lq.config.HeaderMQConfig;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessagePostProcessor;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * @program: rabbitmq-boot
 * @pageName com.lq
 * @className DelayPublisher
 * @description: headers 生产者
 * @author: liqiang
 * @create: 2023-08-16 11:17
 **/
@SpringBootTest
public class HeadersPublisherTest {

    @Autowired
    private RabbitTemplate rabbitTemplate;

    @Test
    public void publish(){
        rabbitTemplate.convertAndSend(HeaderMQConfig.EXCHANGE_NAME, "", "headers any 生产者", new MessagePostProcessor() {
            @Override
            public Message postProcessMessage(Message message) throws AmqpException {
                MessageProperties messageProperties = message.getMessageProperties();
                messageProperties.setHeader("name","jack");
                messageProperties.setHeader("age","23");
                return message;
            }
        });
    }
}
