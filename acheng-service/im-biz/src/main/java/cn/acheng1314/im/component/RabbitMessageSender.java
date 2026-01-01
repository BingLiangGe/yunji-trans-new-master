package cn.acheng1314.im.component;

import cn.acheng1314.im.message.ImMqSendMessage;
import cn.acheng1314.rabbitmq.config.RabbitProducer;
import cn.acheng1314.rabbitmq.constants.RabbitConstants;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.io.Serializable;
import java.util.List;

/**
 * MQ消息组件类
 */
@Slf4j
@Service
public class RabbitMessageSender {

    @Autowired
    private RabbitProducer rabbitProducer;

    /**
     * 初始化交换机
     */
    @PostConstruct
    public void init() {
        rabbitProducer.declareTopicExchange(RabbitConstants.TRANS_EXCHANGE);
    }

    /**
     * 消息发送给单个用户的所有客户端
     *
     * @param userId  用户id
     * @param message 推送的消息
     * @return
     */
    public void send(String userId, Serializable message) {
        send(messageConverter(null, false, message).userId(userId).toJSONString());
    }

    /**
     * 消息发送给多个用户的所有客户端点
     *
     * @param userIds 用户id列表
     * @param message 推送的消息
     * @return
     */
    public void send(List<String> userIds, Serializable message) {
        send(messageConverter(null, false, message).userIds(userIds).toJSONString());
    }

    /**
     * 只推送给单个用户的某一个指定的clientType客户端
     *
     * @param userId     账号
     * @param clientType 客户端类型
     * @param message    推送的消息
     * @return
     */
    public void send(String userId, String clientType, Serializable message) {
        send(messageConverter(clientType, false, message).userId(userId).toJSONString());
    }

    /**
     * 推送给除clientType客户端外的其他客户端
     *
     * @param userId     用户id
     * @param clientType 排除推送的客户端类型
     * @param message    消息
     * @return
     */
    public void excludeClientTypeSend(String userId, String clientType, Serializable message) {
        send(messageConverter(clientType, true, message).userId(userId).toJSONString());
    }

    /**
     * 封装返回消息体
     *
     * @param clientType        客户端类型
     * @param clientTypeExclude 是否发送消息时是否排除该客户端
     * @param message           消息实体
     * @return
     */
    private ImMqSendMessage messageConverter(String clientType, boolean clientTypeExclude, Serializable message) {
        return ImMqSendMessage.builder()
                .clientType(clientType)
                .clientTypeExclude(clientTypeExclude)
                .message(message);
    }

    /**
     * 推送
     *
     * @param message 消息体
     */
    private void send(String message) {
        rabbitProducer.sendMQMessageAtOnce(message, RabbitConstants.TRANS_EXCHANGE, RabbitConstants.TRANS_IM_ROUTE_KEY);
    }
}
