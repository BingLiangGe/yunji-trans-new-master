package cn.acheng1314.rabbitmq.config;

import cn.acheng1314.rabbitmq.enums.QueueEnum;
import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitAdmin;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;


@Configuration
public class RabbitmqConfig {

    @Bean("pushExchange")
    public DirectExchange payExchange() {
        return new DirectExchange(QueueEnum.PUSH.getExchange());
    }

    @Bean("pushExchangeDLX")
    public DirectExchange dlxPayExchange() {
        return new DirectExchange(QueueEnum.PUSH_DLX.getExchange());
    }

    /**
     * 声明死信队列
     *
     * @return
     */
    @Bean("deadLetterQueue")
    public Queue deadLetterQueue() {
        return new Queue(QueueEnum.PUSH_DLX.getQueue());
    }

    // 下单支付成功
    @Bean("directPushQueue")
    public Queue directPayQueue() {
        return QueueBuilder.durable(QueueEnum.PUSH.getQueue())
                .withArgument("x-dead-letter-exchange", QueueEnum.PUSH_DLX.getExchange())//设置死信交换机
                .withArgument("x-message-ttl", 10 * 1000)
                .withArgument("x-dead-letter-routing-key", QueueEnum.PUSH_DLX.getRouteKey())//设置死信routingKey
                .build();
    }

    // 3.订单队列与交换机绑定
    @Bean
    Binding bindingExchangeOrderDicQueue(@Qualifier("directPushQueue") Queue queue, @Qualifier("pushExchange") DirectExchange directExchange) {
        return BindingBuilder.bind(queue).to(directExchange).with(QueueEnum.PUSH.getRouteKey());
    }


    /**
     * 将死信队列绑定到交换机上
     *
     * @return
     */
    @Bean
    public Binding directBinding(@Qualifier("pushExchangeDLX") DirectExchange exchange, @Qualifier("deadLetterQueue") Queue queue) {
        return BindingBuilder.bind(queue).to(exchange).with(QueueEnum.PUSH_DLX.getRouteKey());
    }

    @Autowired
    private ConnectionFactory connectionFactory;

    @Bean
    RabbitAdmin rabbitAdmin() {
        return new RabbitAdmin(connectionFactory);
    }


}