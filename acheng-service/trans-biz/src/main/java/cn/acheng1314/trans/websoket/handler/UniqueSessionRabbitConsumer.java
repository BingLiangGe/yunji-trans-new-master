package cn.acheng1314.trans.websoket.handler;

import acheng1314.cn.model.ResponseWrap;
import acheng1314.cn.util.SnowFlake;
import cn.acheng1314.im.enums.ImClientTypeEnum;
import cn.acheng1314.netty.pojo.Session;
import cn.acheng1314.rabbitmq.config.RabbitProducer;
import cn.acheng1314.rabbitmq.constants.RabbitConstants;
import cn.acheng1314.trans.components.INettySessionService;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.rabbitmq.client.AMQP;
import com.rabbitmq.client.Channel;
import com.rabbitmq.client.DefaultConsumer;
import com.rabbitmq.client.Envelope;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

@Slf4j
@Component
public class UniqueSessionRabbitConsumer {

    @Autowired
    private RabbitProducer rabbitProducer;

    @Autowired
    private ConnectionFactory connectionFactory;

    @Autowired
    private INettySessionService nettySessionService;

    @PostConstruct
    public void consumer() throws IOException {
        rabbitProducer.declareTopicExchange(RabbitConstants.TRANS_UNIQUE_SESSION_EXCHANGE);
        //创建临时管道
        Channel channel = connectionFactory.createConnection().createChannel(false);

        String queue = SnowFlake.nextStrId("trans-session");

        //获取临时管道队列
        channel.queueDeclare(queue, false, true, true, null);

        //基于routingKey绑定队列和交换机
        channel.queueBind(queue, RabbitConstants.TRANS_UNIQUE_SESSION_EXCHANGE, RabbitConstants.TRANS_UNIQUE_SESSION_ROUTE_KEY);

        //消费消息
        channel.basicConsume(queue, true, new DefaultConsumer(channel) {
            @Override
            public void handleDelivery(String consumerTag, Envelope envelope, AMQP.BasicProperties properties, byte[] body) {
                close(new String(body, StandardCharsets.UTF_8));
            }
        });
    }

    /**
     * 移除session
     *
     * @param jsonBody mq发送过来的需要踢出的session标记信息
     */
    private void close(String jsonBody) {
        JSONObject jsonObject = JSON.parseObject(jsonBody);
        String sessionId = jsonObject.getString("sessionId"); // sessionId标记
        String imei = jsonObject.getString("imei"); // 设备号
        String clientType = jsonObject.getString("clientType"); // 登录的客户端标识
        String parentClientType = jsonObject.getString("parentClientType"); // 登录的大端
        Session session = nettySessionService.getSessionFromGroup(sessionId);
        // 如果session不等于空
        // 并且当前的设备号与需要被踢出的设备号一致
        // 并且客户端 PC MOBILE DEVICE 大端一致
        if (null != session
                && imei.equals(session.getAttribute("imei"))
                && ImClientTypeEnum.getClientTypeParentEnum(session.getAttribute("clientType")).name().equals(parentClientType)) {
            session.sendText(ResponseWrap.<Void>instance()
                    .initHttpCode(HttpStatus.CONFLICT, String.format("您的账号在%s客户端上线，如非本人操作，请联系客服。", clientType))
                    .toJSONString()
            );
            session.flush();
            session.close();
        }
    }

}
