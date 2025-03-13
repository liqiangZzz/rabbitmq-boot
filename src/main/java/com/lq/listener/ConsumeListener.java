package com.lq.listener;

import com.lq.config.RabbitMQConfig;
import com.rabbitmq.client.Channel;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.io.IOException;

/**
 * @program: rabbitmq-boot
 * @pageName com.lq.listener
 * @className ConsumeListener
 * @description: 消费者
 * @author: liqiang
 * @create: 2023-08-14 17:48
 **/
@Component
public class ConsumeListener {

    /**
     * 开启手动ack 即可获取 Channel
     *
     * @param msg     消息内容
     * @param channel RabbitMQ通道
     * @param message 消息对象，包含消息的详细属性
     * @throws IOException 抛出IO异常
     */
    @RabbitListener(queues = RabbitMQConfig.QUEUE)
    private void consumer(String msg, Channel channel, Message message) throws IOException {
        // 获取消息属性
        MessageProperties properties = message.getMessageProperties();
        // 获取消息的相关ID
        String correlationId = properties.getCorrelationId();
        // 打印接收到的消息内容
        System.out.println("收到消息 -->" + msg);
        // 打印消息的唯一标识
        System.out.println("唯一标识 -->" + correlationId);
        // 手动确认消息处理完成
        channel.basicAck(properties.getDeliveryTag(), false);
    }
}
