package cn.acheng1314.trans.im;

import acheng1314.cn.util.SnowFlake;
import cn.acheng1314.im.message.ImMqSendMessage;
import cn.acheng1314.rabbitmq.config.RabbitProducer;
import cn.acheng1314.rabbitmq.constants.RabbitConstants;
import cn.acheng1314.trans.enums.ActionEnum;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.rabbitmq.client.AMQP;
import com.rabbitmq.client.Channel;
import com.rabbitmq.client.DefaultConsumer;
import com.rabbitmq.client.Envelope;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;

@Slf4j
@Component
public class ImRabbitConsumer {

    @Autowired
    private RabbitProducer rabbitProducer;

    @Autowired
    private ConnectionFactory connectionFactory;

    @Autowired
    private ImSender imSender;

    @PostConstruct
    public void consumer() throws IOException {
        rabbitProducer.declareTopicExchange(RabbitConstants.TRANS_EXCHANGE);
        //创建临时管道
        Channel channel = connectionFactory.createConnection().createChannel(false);

        String queue = SnowFlake.nextStrId("trans-im");

        //获取临时管道队列
        channel.queueDeclare(queue, false, true, true, null);

        //基于routingKey绑定队列和交换机
        channel.queueBind(queue, RabbitConstants.TRANS_EXCHANGE, RabbitConstants.TRANS_IM_ROUTE_KEY);

        //消费消息
        channel.basicConsume(queue, true, new DefaultConsumer(channel) {
            @Override
            public void handleDelivery(String consumerTag, Envelope envelope, AMQP.BasicProperties properties, byte[] body) {
                invoke(new String(body, StandardCharsets.UTF_8));
            }
        });
    }

    /**
     * 执行im推送机制
     *
     * @param jsonBody mq发送过来的IM消息体
     */
    private void invoke(String jsonBody) {
        log.info(jsonBody);
        //Im传递的消息体
        ImMqSendMessage message = JSON.parseObject(jsonBody, ImMqSendMessage.class);
        //返回给客户端的报文数据
        JSONObject result = JSON.parseObject(jsonBody).getJSONObject("message");
        //返回标识添加action参数
        result.put("action", ActionEnum.im.getAction());
        List<String> userIds = message.getUserIds();
        int userNum = userIds.size();
        /**
         * 给列表中的所有用户的所有客户端点发送消息
         * 使用并行流进行多线程推送，如果内部包含其他数据操作逻辑，请自定义线程执行
         */
        if (userNum > 1) {
            userIds.parallelStream().forEach(userId -> imSender.send(userId, result.toJSONString()));
            return;
        }
        /**
         * 给指定用户所有登录的客户端推送消息，排除指定的客户端
         */
        if (userNum == 1 && message.isClientTypeExclude() && StringUtils.isNotBlank(message.getClientType())) {
            imSender.excludeClientTypeSend(userIds.get(0), message.getClientType(), result.toJSONString());
            return;
        }
        /**
         * 给指定用户并指定的客户端发送消息
         */
        if (userNum == 1 && !message.isClientTypeExclude() && StringUtils.isNotBlank(message.getClientType())) {
            imSender.send(userIds.get(0), message.getClientType(), result.toJSONString());
            return;
        }
        /**
         * 给指定用户的所有客户端发送消息
         */
        if (userNum == 1) imSender.send(userIds.get(0), result.toJSONString());
    }

}
