package com.lq.config;

import org.springframework.amqp.core.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * @program: rabbitmq-boot
 * @pageName com.lq.config
 * @className RabbitMQConfig
 * @description: rabibtmq 配置
 * @author: liqiang
 * @create: 2023-08-14 17:17
 **/
@Configuration
public class RabbitMQConfig {

    /**
     * 定义交换机名称
     */
    public static final String EXCHANGE = "boot-topic";
    /**
     * 定义队列名称
     */
    public static final String QUEUE = "boot-queue";
    /**
     * 定义路由键，使用通配符匹配特定消息
     */
    public static final String ROUTING_KEY = "*.black.*";

    /**
     * 创建一个类型为topic的交换机
     *
     * @return Exchange对象，表示一个声明为topic类型的交换机
     */
    @Bean
    public Exchange bootExchange() {
        return ExchangeBuilder.topicExchange(EXCHANGE).build();
    }

    /**
     * 创建一个名为bootQueue的Bean，该Bean代表一个RabbitMQ队列
     * 使用QueueBuilder的durable方法确保队列是持久化的，即队列中的消息在RabbitMQ服务重启后仍然存在
     * 队列的名称由QUEUE常量定义
     *
     * @return 返回一个持久化的Queue对象，用于RabbitMQ中的消息队列
     */
    @Bean
    public Queue bootQueue() {
        return QueueBuilder.durable(QUEUE).build();
    }

    /**
     * 创建一个绑定对象，用于将队列绑定到交换机
     *
     * @param bootExchange 交换机对象，用于接收消息
     * @param bootQueue 队列对象，用于存储消息
     * @return 返回一个绑定对象，它将队列绑定到交换机，并指定路由键
     */
    @Bean
    public Binding bootBinding(Exchange bootExchange, Queue bootQueue) {
        // 将队列绑定到交换机上，并指定路由键
        return BindingBuilder.bind(bootQueue).to(bootExchange).with(ROUTING_KEY).noargs();
    }


}
