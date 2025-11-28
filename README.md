# RabbitMQ Boot 项目说明

## 项目简介

本项目是一个基于 Spring Boot 和 RabbitMQ 的消息队列实现示例，展示了多种 RabbitMQ 消息模式的使用方法，包括：

- 基础 Topic 模式消息收发
- 死信队列（Dead Letter Queue）
- 延迟消息队列
- Headers Exchange 路由模式

项目采用 Maven 构建，适用于学习和理解 RabbitMQ 在 Spring Boot 环境下的各种应用场景。

## 技术栈

- Java 8
- Spring Boot 2.6.3
- Spring AMQP (spring-boot-starter-amqp)
- RabbitMQ Server
- Maven 3.x

## 项目结构

```
src/
├── main/
│   ├── java/com/lq/
│   │   ├── config/              # RabbitMQ 配置类
│   │   │   ├── DeadLetterConfig.java     # 死信队列配置
│   │   │   ├── DelayMQConfig.java       # 延迟消息配置
│   │   │   ├── HeaderMQConfig.java      # Headers Exchange 配置
│   │   │   └── RabbitMQConfig.java      # 基础 Topic 配置
│   │   ├── listener/            # 消息监听器
│   │   │   ├── ConsumeListener.java     # 基础消息消费者
│   │   │   └── DeadListener.java        # 死信队列监听器
│   │   └── RabbitMQBootApplication.java # Spring Boot 启动类
│   └── resources/
│       └── application.yml      # 应用配置文件
└── test/java/com/lq/            # 测试用例
    ├── DeadPublisherTest.java   # 死信队列消息发送测试
    ├── DelayPublisherTest.java  # 延迟消息发送测试
    ├── HeadersPublisherTest.java# Headers 消息发送测试
    └── PublisherTest.java       # 基础消息发送测试
```

## 功能模块详解

### 1. 基础 Topic 模式

#### 配置说明
- 交换机名称：`boot-topic`
- 队列名称：`boot-queue`
- 路由键模式：`*.black.*` （匹配包含 black 的三级路由键）

#### 使用示例
```java
// 发送消息
rabbitTemplate.convertAndSend(RabbitMQConfig.EXCHANGE, "big.black.dog", "大黑狗");

// 接收消息
@RabbitListener(queues = RabbitMQConfig.QUEUE)
private void consumer(String msg, Channel channel, Message message) {
    System.out.println("收到消息 -->" + msg);
    // 手动确认消息
    channel.basicAck(properties.getDeliveryTag(), false);
}
```

### 2. 死信队列（DLQ）

#### 配置说明
- 正常交换机：`normal-exchange`
- 正常队列：`normal-queue` （设置了死信交换机和路由键）
- 死信交换机：`dead-exchange`
- 死信队列：`dead-queue`

#### 触发条件
消息进入死信队列的三种情况：
1. 消息被拒绝（basic.reject 或 basic.nack）且 requeue=false
2. 消息过期（TTL）
3. 队列达到最大长度

#### 使用示例
```java
// 发送消息到正常队列
rabbitTemplate.convertAndSend(DeadLetterConfig.NORMAL_EXCHANGE, "normal.abc", "dead letter");

// 消费者拒绝消息，触发死信
@RabbitListener(queues = DeadLetterConfig.NORMAL_QUEUE)
public void consume(String msg, Channel channel, Message message) {
    System.out.println("接收到normal队列的消息：" + msg);
    // 拒绝消息，使其进入死信队列
    channel.basicReject(message.getMessageProperties().getDeliveryTag(), false);
}

// 死信队列消费者
@RabbitListener(queues = DeadLetterConfig.DEAD_QUEUE)
public void deadConsume(String msg) {
    System.out.println("接收到dead队列的消息：" + msg);
}
```

### 3. 延迟消息

#### 配置说明
- 延迟交换机：`delayed-exchange`（自定义类型 x-delayed-message）
- 延迟队列：`delayed-queue`
- 路由键：`delayed.#`

#### 使用示例
```java
// 发送延迟消息（延迟3秒）
rabbitTemplate.convertAndSend(DelayMQConfig.DELAYED_EXCHANGE, "delayed.abc", "延时队列", 
    new MessagePostProcessor() {
        @Override
        public Message postProcessMessage(Message message) {
            message.getMessageProperties().setDelay(3000); // 延迟3秒
            return message;
        }
    });
```

### 4. Headers Exchange 模式

#### 配置说明
- Headers 交换机：`headers-exchange`
- Headers 队列：`headers-queue`
- 匹配规则：任意匹配 name=jack 或 age=25

#### 使用示例
```java
// 发送带 headers 的消息
rabbitTemplate.convertAndSend(HeaderMQConfig.EXCHANGE_NAME, "", "headers 消息",
    new MessagePostProcessor() {
        @Override
        public Message postProcessMessage(Message message) {
            message.getMessageProperties().setHeader("name", "jack");
            message.getMessageProperties().setHeader("age", "25");
            return message;
        }
    });

// 消费者监听
// 根据配置，只有包含 name=jack 或 age=25 的消息才会被路由到 headers-queue
```

## 配置文件说明

在 `application.yml` 中配置 RabbitMQ 连接信息：

```yaml
spring:
  rabbitmq:
    host: 192.168.186.131      # RabbitMQ 服务器地址
    port: 5672                 # 端口
    username: guest            # 用户名
    password: guest            # 密码
    virtual-host: /            # 虚拟主机
    listener:
      simple:
        acknowledge-mode: manual # 手动 ACK 确认
        prefetch: 5              # 预取消息数量
    publisher-confirm-type: correlated # 开启发布确认
    publisher-returns: true            # 开启发布返回
```

## 运行测试

项目提供了完整的测试用例来演示各种消息模式：

1. 运行基础消息测试：
   ```
   mvn test -Dtest=PublisherTest#publish
   ```

2. 运行死信队列测试：
   ```
   mvn test -Dtest=DeadPublisherTest#publish
   ```

3. 运行延迟消息测试：
   ```
   mvn test -Dtest=DelayPublisherTest#publish
   ```

4. 运行 Headers 消息测试：
   ```
   mvn test -Dtest=HeadersPublisherTest#publish
   ```

## 注意事项

1. 确保 RabbitMQ 服务器运行在配置的地址和端口上
2. 延迟消息需要安装 RabbitMQ 的延迟消息插件（rabbitmq-delayed-message-exchange）
3. 死信队列的消息处理需要特别注意避免消息循环
4. 在生产环境中应适当调整预取消息数量和确认机制