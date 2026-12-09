# RabbitMQ 入门：发送一条延迟消息，从缓存队列到死信队列

订单创建后，希望过一段时间再检查是否付款，怎么实现？这里用项目中的 **TTL + 死信交换机**，演示一条消息等待 5 秒后再被消费的过程，无需安装延迟消息插件。

## 1. 先看懂消息走哪条路

![延迟消息流转图](images/rabbitmq-delay-flow.png)

- **交换机（Exchange）**：根据路由规则，把消息送进队列。本例使用 Direct 交换机，路由键必须与绑定键匹配。
- **缓存队列 `delay.queue`**：暂存消息，等待过期。这里也叫缓冲队列，是承担等待职责的普通 RabbitMQ 队列。
- **TTL**：消息在队列中的存活时间。本例设置为 `5000` 毫秒，即 5 秒。
- **死信交换机 `dead.direct`**：接收缓存队列转发的过期消息，再路由到死信队列 `dead.queue`。

**本例的“死信”由消息过期产生，仍然可以被消费，并不代表消息内容损坏。**

## 2. 配置缓存队列：告诉消息过期后去哪里

前提：项目已引入 `spring-boot-starter-amqp` 并配置 RabbitMQ 连接。下面省略 `package` 和 `import`；配置类、监听类须能被 Spring 扫描到。

在 `yefeng-common` 的 `MessageConfig` 中：

```java
@Component
public class MessageConfig {

    @Bean
    public Declarables deadLetterDemo() {
        DirectExchange bufferExchange = new DirectExchange("delay.direct");

        Queue bufferQueue = QueueBuilder.durable("delay.queue")
                .deadLetterExchange("dead.direct") // 过期后发往哪个交换机
                .deadLetterRoutingKey("dead")     // 转发时使用哪个路由键
                .build();

        return new Declarables(
                bufferExchange, bufferQueue,
                BindingBuilder.bind(bufferQueue)
                        .to(bufferExchange).with("delay"));
    }
}
```

`@Bean` 把声明交给 Spring；连接 RabbitMQ 后，Spring AMQP 会声明这些交换机、队列和绑定。`with("delay")` 表示：发送到 `delay.direct`、路由键为 `delay` 的消息，可以进入 `delay.queue`。

两个 `deadLetter...` 配置写在**缓存队列**上，分别对应 RabbitMQ 参数 `x-dead-letter-exchange`、`x-dead-letter-routing-key`。这里只指定转发目标，目标交换机和队列由下一段代码声明。项目已有的消息转换器继续保留。

## 3. 配置死信队列，并监听它

在 `yefeng-order` 的 `MQListen` 中：

```java
@Slf4j
@Component
public class MQListen {

    @RabbitListener(bindings = @QueueBinding(
            value = @Queue(name = "dead.queue", durable = "true"),
            exchange = @Exchange(name = "dead.direct"),
            key = "dead"
    ))
    public void listenDeadQueue(String msg) {
        log.info("死信队列收到消息：{}", msg);
    }
}
```

这段注解同时声明死信队列、死信交换机及其绑定，并让方法监听 `dead.queue`。绑定键 `dead` 与前面配置的死信路由键一致。

**不要给 `delay.queue` 配置消费者。** 否则消息可能在过期前就被取走，无法完成这次延迟流转。

## 4. 发送一条存活 5 秒的消息

在 `yefeng-user` 的 `UserServiceImpl` 中，使用已经注入的 `RabbitTemplate`：

```java
@Override
public void sendPayOrder() {
    String msg = "这是一条延迟消息";

    rabbitTemplate.convertAndSend(
            "delay.direct", // 接收消息的交换机
            "delay",        // 与缓存队列的绑定键匹配
            msg,            // 消息内容
            message -> {
                // 单条消息的 TTL：单位是毫秒，API 接收字符串
                message.getMessageProperties().setExpiration("5000");
                return message;
            });

    log.info("已调用发送，消息 TTL 为 5 秒");
}
```

`convertAndSend` 先把内容转换成消息，再通过最后的回调设置消息属性。`return message` 将设置完成的消息交回发送流程。TTL 从消息进入队列开始计算。

消息在 `delay.queue` 中过期后，**RabbitMQ 根据死信配置自动转发**，业务代码无需再次发送。

## 5. 验证：发出去之后发生了什么

![消息等待与消费的时间示意图](images/rabbitmq-delay-timeline.png)

1. 先启动 `yefeng-order`，确保死信交换机、队列和绑定已声明，再启动 `yefeng-user`。两端连接同一个 RabbitMQ virtual host（虚拟主机）。
2. 调用项目已有接口：`GET http://localhost:18081/api/user/pay`。
3. 正常情况下，约 5 秒后订单服务输出：`死信队列收到消息：这是一条延迟消息`。

在管理页面可以观察 `delay.queue` 的消息数先增加、后减少。`dead.queue` 的消息可能马上被消费，因此看到它为 0 条，也可能是正常现象。以上是预期过程示意。

## 6. 初学者容易踩的坑

- **过期后没有进入死信队列**：检查 `dead.direct` 是否存在、绑定键是否为 `dead`，以及两端是否连接同一虚拟主机。缺少有效死信目标，过期消息可能丢失。
- **修改队列参数后启动报错**：同名已有队列的参数须兼容，直接改代码通常不能覆盖原参数；练习时可换一个新队列名验证。
- **5 秒不等于精确定时**：混用不同消息 TTL 可能出现队头阻塞，后面的短 TTL 消息要等待前面的消息；积压和消费耗时也会让处理更晚。

如果用于订单超时取消，消费者收到消息后还需要检查订单是否已付款，并保证重复消费不会重复取消。
