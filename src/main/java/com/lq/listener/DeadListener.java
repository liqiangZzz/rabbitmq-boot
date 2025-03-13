package com.lq.listener;

import com.lq.config.DeadLetterConfig;
import com.rabbitmq.client.Channel;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.io.IOException;

/**
 * @program: rabbitmq-boot
 * @pageName com.lq.listener
 * @className DeadListener
 * @description: 死信队列 监听
 * @author: liqiang
 * @create: 2023-08-15 17:34
 **/
@Component
public class DeadListener {


    /**
     * 监听并处理来自 DeadLetterConfig.NORMAL_QUEUE 队列的消息
     * 该方法通过RabbitListener注解指定监听的队列，当接收到消息时会被自动调用
     *
     * @param msg     消息内容，以字符串形式接收
     * @param channel RabbitMQ通道，用于执行后续的消息确认操作
     * @param message 完整的消息对象，包含消息属性和内容
     * @throws IOException 当消息处理或通道操作失败时抛出
     */
    @RabbitListener(queues = DeadLetterConfig.NORMAL_QUEUE)
    public void consume(String msg, Channel channel, Message message) throws IOException {
        // 打印接收到的消息内容
        System.out.println("接收到normal队列的消息：" + msg);
        // 拒绝当前消息，将其从队列中移除，但不重新入队
        channel.basicReject(message.getMessageProperties().getDeliveryTag(), false);
        // 发送Nack确认，通知RabbitMQ该消息已被处理，且不重新入队
        channel.basicNack(message.getMessageProperties().getDeliveryTag(), false, false);
    }

    /**
     * 监听并处理来自DeadLetterConfig.DEAD_QUEUE 队列的消息
     * 该方法通过RabbitListener注解指定监听的队列，当 DeadLetterConfig.DEAD_QUEUE中有消息到达时，自动调用该方法进行消息处理
     *
     * @param msg     消息内容，作为字符串传递给消费者
     * @param channel RabbitMQ通道，用于与RabbitMQ服务器进行通信
     * @param message 完整的消息对象，包含消息头和消息体，用于获取更详细的消息信息
     * @throws IOException 当消息处理过程中发生I/O错误时抛出
     */
    @RabbitListener(queues = DeadLetterConfig.DEAD_QUEUE)
    public void deadConsume(String msg, Channel channel, Message message) throws IOException {
        System.out.println("接收到dead队列的消息：" + msg);
    }
}
