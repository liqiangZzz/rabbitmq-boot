package com.lq.config;

import org.springframework.amqp.core.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.HashMap;
import java.util.Map;

/**
 * @program: rabbitmq-boot
 * @pageName com.lq.config
 * @className DelayMQConfig
 * @description: 延时配置
 * @author: liqiang
 * @create: 2023-08-16 10:40
 **/
@Configuration
public class DelayMQConfig {
    /**
     * 延迟交换机
     */
    public static final String DELAYED_EXCHANGE = "delayed-exchange";
    /**
     * 延迟队列
     */
    public static final String DELAYED_QUEUE = "delayed-queue";
    /**
     * 延迟路由键
     */
    public static final String DELAYED_ROUTING_KEY = "delayed.#";


    /**
     * 创建并配置一个延时交换机
     *
     * @return Exchange 实例，包含延时消息交换机的配置
     */
    @Bean
    public Exchange delayedExchange() {
        // 初始化交换机的配置参数
        Map<String, Object> arguments = new HashMap<>();
        // 指定延时交换机的消息路由模式为 topic
        arguments.put("x-delayed-type", "topic");
        // 使用 CustomExchange 类创建交换机实例
        // 指定交换机名称、类型、是否持久化、是否自动删除以及配置参数
        return new CustomExchange(DELAYED_EXCHANGE, "x-delayed-message", true, false, arguments);
    }


    /**
     * 创建一个延迟队列
     * <p>
     * 该方法使用RabbitMQ的QueueBuilder类来构建一个持久化的队列，队列名称由常量DELAYED_QUEUE指定
     * 队列的持久化意味着即使RabbitMQ服务重启，队列也会被保留
     *
     * @return 返回一个声明为延迟队列的Queue实例
     */
    @Bean
    public Queue delayedQueue() {
        return QueueBuilder.durable(DELAYED_QUEUE).build();
    }


    /**
     * 创建一个绑定对象，用于将延迟队列绑定到延迟交换机
     *
     * @param delayedQueue    延迟队列，用于存储需要延迟处理的消息
     * @param delayedExchange 延迟交换机，用于接收并处理延迟消息
     * @return 返回一个绑定对象，该对象定义了消息如何从延迟交换机路由到延迟队列
     */
    @Bean
    public Binding delayedBinding(Queue delayedQueue, Exchange delayedExchange) {
        // 使用BindingBuilder工具类创建绑定，指定路由键为DELAYED_ROUTING_KEY，不使用额外参数
        return BindingBuilder.bind(delayedQueue).to(delayedExchange).with(DELAYED_ROUTING_KEY).noargs();
    }
}
