package cn.acheng1314.rabbitmq.config;

import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.MessagePostProcessor;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitAdmin;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class RabbitProducer {

    @Autowired
    private RabbitTemplate rabbitTemplate;

    @Autowired
    private RabbitAdmin rabbitAdmin;


    /**
     * 创建Topic交换机
     *
     * @param exchangeName
     */
    public void declareTopicExchange(String exchangeName) {
        TopicExchange exchange = new TopicExchange(exchangeName);
        rabbitAdmin.declareExchange(exchange);
    }

    /**
     * queue绑定Topic交换机
     *
     * @param queueName
     * @param routeKey
     */
    public void declareQueueBindTopicExchange(String queueName, String exchangeName, String routeKey) {
        rabbitAdmin.declareBinding(BindingBuilder.bind(new Queue(queueName)).to(new TopicExchange(exchangeName)).with(routeKey));
    }

    /**
     * 需要手动确认的发送消息
     *
     * @param content 消息内容
     */
    public void sendMQMessageAtOnce(String content, String exchange, String routeKey) {
        if (StringUtils.isAnyBlank(exchange, routeKey)) throw new NullPointerException("交换机或者路由键不能为空！");
        MessagePostProcessor processor = message -> {
            message.getMessageProperties().setExpiration(String.valueOf(0));
            return message;
        };
        rabbitTemplate.convertAndSend(exchange, routeKey, content, processor);
    }
}
