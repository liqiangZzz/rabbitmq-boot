package com.lq.config;

import org.springframework.amqp.core.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.HashMap;
import java.util.Map;

/**
 * @program: rabbitmq-boot
 * @pageName com.lq.config
 * @className HeaderConfig
 * @description: headers模式配置
 * @author: liqiang
 * @create: 2023-08-16 16:19
 **/
@Configuration
public class HeaderMQConfig {
    /**
     * 消息头交换机
     */
    public static final String EXCHANGE_NAME = "headers-exchange";

    /**
     * 消息头队列
     */
    public static final String QUEUE_NAME = "headers-queue";


    /**
     * 配置并返回一个Headers Exchange的Bean
     * Headers Exchange是RabbitMQ中的一种消息交换方式，它允许通过任意的键值对匹配来路由消息
     * 这种交换方式提供了更高的灵活性，但可能牺牲一些性能
     *
     * @return HeadersExchange实例，用于RabbitMQ的消息交换
     */
    @Bean
    public HeadersExchange headersExchange() {
        return new HeadersExchange(EXCHANGE_NAME);
    }

    /**
     * 创建一个 durable（持久化）的队列
     *
     * @return 返回一个持久化的队列实例
     */
    @Bean
    public Queue headersQueue() {
        return QueueBuilder.durable(QUEUE_NAME).build();
    }

    /**
     * 创建一个基于头部信息的绑定
     *
     * 此方法定义了如何将消息队列与交换机基于特定的头部信息进行绑定
     * 在RabbitMQ中，这种绑定方式允许消息根据头部中的键值对匹配到指定的队列
     *
     * @return Binding 返回一个Binding对象，它代表了队列与交换机之间的绑定关系
     */
    @Bean
    public Binding headerBinding() {
        // 初始化一个Map来存储头部信息的键值对
        Map<String, Object> headerKeys = new HashMap<>();
        // 添加匹配条件：消息头部必须包含name为jack
        headerKeys.put("name", "jack");
        // 添加匹配条件：消息头部必须包含age为25
        headerKeys.put("age", "25");
        // 创建并返回一个Binding对象，它将特定的队列与交换机绑定，并指定匹配规则为任意一个头部信息匹配即可
        return BindingBuilder.bind(headersQueue()).to(headersExchange()).whereAny(headerKeys).match();
    }
}
