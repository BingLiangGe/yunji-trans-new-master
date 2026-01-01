package cn.acheng1314.trans.proccess;

import acheng1314.cn.exceptions.ValidFailedException;
import cn.acheng1314.netty.pojo.Session;
import cn.acheng1314.pay.utils.StringUtils;
import cn.acheng1314.trans.components.INettySessionService;
import cn.acheng1314.trans.translation.common.constants.RedisPrefixKey;
import com.alibaba.fastjson.JSONObject;
import com.rabbitmq.client.Channel;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitHandler;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;


@Component
@Slf4j
@RabbitListener(queues = "cloud_manager_push_queue")
public class PayProcessReceiver {

    @Autowired
    private INettySessionService nettySessionService;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @RabbitHandler
    public void onMessage(String params, Message message, Channel channel) throws Exception {
        log.info("-----MQ收到WS推送信息{}", params);
        try {
            process(params);
        }catch (Exception e){
            log.info("-----WS推送信息失败{}，失败原因{}", params, e.getMessage());
            //抛出异常，不然mq不会重试
            throw e;
        }
    }

    /**
     * @param message
     * @see cn.acheng1314.trans.dto.ws.BaseModel data
     */
    public void process(String message) throws ValidFailedException {
        JSONObject object = JSONObject.parseObject(message);
        String deviceTag = object.getString("deviceTag");
        String sessionId = (String) redisTemplate.opsForHash().get(RedisPrefixKey.sessionMapKey(), deviceTag);
        if (StringUtils.isBlank(sessionId)) {
            throw new ValidFailedException("session失效");
        }
        Session session = nettySessionService.getSessionFromGroup(sessionId);
        if (session == null) {
            throw new ValidFailedException("session失效");
        }
        if (!session.isActive()) {
            throw new ValidFailedException("session失效");
        }

        session.sendText(object.getString("data"));
    }
}
