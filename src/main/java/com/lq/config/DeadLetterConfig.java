package com.lq.config;

import org.springframework.amqp.core.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * @program: rabbitmq-boot
 * @pageName com.lq.config
 * @className DeadLetterConfig
 * @description: 死信队列配置
 * @author: liqiang
 * @create: 2023-08-15 17:27
 **/
@Configuration
public class DeadLetterConfig {

    /**
     * 正常交换-交换机
     */
    public static final String NORMAL_EXCHANGE = "normal-exchange";
    /**
     * 正常交换-正常队列
     */
    public static final String NORMAL_QUEUE = "normal-queue";
    /**
     * 正常交换-路由键
     */
    public static final String NORMAL_ROUTING_KEY = "normal.#";

    /**
     * 死信-交换机
     */
    public static final String DEAD_EXCHANGE = "dead-exchange";
    /**
     * 死信-队列
     */
    public static final String DEAD_QUEUE = "dead-queue";
    /**
     * 死信-路由键
     */
    public static final String DEAD_ROUTING_KEY = "dead.#";

    /**
     * 创建一个名为NORMAL_EXCHANGE的普通交换器
     *
     * @return Exchange 实例，类型为topicExchange，名称为NORMAL_EXCHANGE
     */
    @Bean
    public Exchange normalExchange() {
        return ExchangeBuilder.topicExchange(NORMAL_EXCHANGE).build();
    }

    /**
     * 创建一个正常队列，并配置其属性
     * <p>
     * 队列的耐久性意味着队列将在服务器重启后仍然存在
     * 死信交换机和路由键用于处理被拒绝的消息，将其发送到特定的死信队列
     * 最大长度限制确保队列不会无限增长，从而保护系统资源
     *
     * @return 返回一个配置了死信处理和长度限制的耐久队列实例
     */
    @Bean
    public Queue normalQueue() {
        return QueueBuilder.durable(NORMAL_QUEUE)
                //被拒绝后信息发送到死信交换机
                .deadLetterExchange(DEAD_EXCHANGE)
                //被拒绝后根据 routingKey 信息发送到死信队列
                .deadLetterRoutingKey("dead.abc").maxLength(1).build();
    }

    /**
     * 创建一个绑定，将普通队列与普通交换机关联起来
     * 此绑定用于定义消息如何从交换机路由到队列
     *
     * @param normalQueue    一个普通队列实例，用于接收消息
     * @param normalExchange 一个普通交换机实例，用于分发消息
     * @return 返回一个绑定实例，它定义了队列如何与交换机绑定以及使用的路由键
     */
    @Bean
    public Binding normalBinding(Queue normalQueue, Exchange normalExchange) {
        // 将普通队列绑定到普通交换机，并指定路由键
        return BindingBuilder.bind(normalQueue).to(normalExchange).with(NORMAL_ROUTING_KEY).noargs();
    }

    /**
     * 创建一个名为deadExchange的Exchange Bean
     * 此Bean用于定义一个主题交换机（topic exchange），主要用于处理死亡信道（dead-letter）相关的消息
     * 死亡信道是RabbitMQ中的一个功能，当消息在队列中过期、被拒绝（acknowledgment）或者队列达到最大长度时，消息会被重新发送到指定的交换机，即此处定义的死亡交换机
     *
     * @return Exchange 返回一个Exchange对象，该对象表示一个主题交换机，用于处理死亡信道的消息
     */
    @Bean
    public Exchange deadExchange() {
        return ExchangeBuilder.topicExchange(DEAD_EXCHANGE).build();
    }

    /**
     * 创建一个名为deadQueue的Bean，该Bean代表一个持久化的队列
     * 用于处理死亡信道，即当消息在队列中过期或被拒绝时，RabbitMQ会自动将消息移动到这个队列中
     * 这有助于进一步处理或分析这些消息，以确定为什么它们没有被成功消费
     *
     * @return Queue 返回一个持久化的队列实例，队列名为DEAD_QUEUE
     */
    @Bean
    public Queue deadQueue() {
        return QueueBuilder.durable(DEAD_QUEUE).build();
    }

    /**
     * 配置并创建一个绑定，用于将死亡队列与死亡交换机关联起来
     * 死亡队列和死亡交换机用于处理消息的死信情况，即消息在正常情况下无法被消费时的处理机制
     *
     * @param deadQueue    死亡队列，用于接收和存储无法被正常消费的消息
     * @param deadExchange 死亡交换机，用于将消息路由到死亡队列
     * @return 返回一个绑定对象，该对象定义了死亡队列与死亡交换机之间的路由关系
     */
    @Bean
    public Binding deadBinding(Queue deadQueue, Exchange deadExchange) {
        return BindingBuilder.bind(deadQueue).to(deadExchange).with(DEAD_ROUTING_KEY).noargs();
    }
}
