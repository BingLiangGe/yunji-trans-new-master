package cn.acheng1314.rabbitmq.enums;

import cn.acheng1314.rabbitmq.constants.QueueConstants;
import lombok.Getter;

@Getter
public enum QueueEnum {

    PUSH(QueueConstants.PUSH_QUEUE, QueueConstants.PUSH_EXCHANGE, QueueConstants.PUSH_ROUT_KEY),
    PUSH_DLX(QueueConstants.PUSH_QUEUE_DLX,QueueConstants.PUSH_EXCHANGE_DLX,QueueConstants.PUSH_ROUT_KEY_DLX);

    private String queue;

    private String exchange;

    private String routeKey;

    QueueEnum(String queue, String exchange, String routeKey) {
        this.queue = queue;
        this.exchange = exchange;
        this.routeKey = routeKey;
    }
}
