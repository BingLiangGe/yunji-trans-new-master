package cn.acheng1314.trans.proccess;

import cn.acheng1314.trans.entity.MqSendFailed;
import cn.acheng1314.trans.service.IMqSendFailedService;
import com.alibaba.fastjson.JSONObject;
import com.rabbitmq.client.Channel;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitHandler;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Component;
import org.springframework.amqp.core.Message;


@Component
@Slf4j
@RabbitListener(queues = "dlx_cloud_manager_pay_success_queue")
public class DLXPayProcessReceiver {

    @Autowired
    private IMqSendFailedService mqSendFailedService;

    @RabbitHandler
    public void onMessage(String params, Message message, Channel channel) throws Exception {
            log.info("收到死信信息：{}", params);
            process(params);
    }

    @Retryable
    public void process(String params) {
        JSONObject object = JSONObject.parseObject(params);
        MqSendFailed failed = MqSendFailed.builder()
                .action(object.getString("action"))
                .tag(object.getString("deviceTag"))
                .message(object.getString("data"))
                .build();
        mqSendFailedService.save(failed);
    }
}
