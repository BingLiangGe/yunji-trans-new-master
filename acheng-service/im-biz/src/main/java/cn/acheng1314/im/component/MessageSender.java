package cn.acheng1314.im.component;

import cn.acheng1314.im.enums.EventTypeEnum;
import cn.acheng1314.im.message.ChatMessage;
import cn.acheng1314.im.message.NoticeMessage;
import com.alibaba.fastjson.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 业务消息推送组件类
 */
@Component
public class MessageSender {

    @Autowired
    private RabbitMessageSender rabbitMessageSender;


    /**
     * 好友聊天消息推送
     */
    public void chatMessageSend(String sender, String receiver, String message, LocalDateTime sendTime) {
        rabbitMessageSender.send(receiver, ChatMessage.withFriend(EventTypeEnum.SEND_FRIEND_MESSAGE, sender, message, sendTime));
    }

    /**
     * 群聊天消息推送
     */
    public void chatMessageSend(List<String> receivers, String sender, String groupId, String message, LocalDateTime sendTime) {
        rabbitMessageSender.send(receivers, ChatMessage.withGroup(EventTypeEnum.SEND_GROUP_MESSAGE, sender, groupId, message, sendTime));
    }

    /**
     * 用户通知类消息
     */
    public void userMessageSend(String receiver, String sender, EventTypeEnum type) {
        rabbitMessageSender.send(receiver, NoticeMessage.withFriend(type, sender));
    }

    /**
     * 群通知类消息
     */
    public void groupMessageSend(List<String> receivers, String sender, String groupId, EventTypeEnum type) {
        rabbitMessageSender.send(receivers, NoticeMessage.withGroup(type, sender, groupId));
    }

    /**
     * baseModel消息体发送
     */
    public void baseModelSend(String receiver, String json) {
        rabbitMessageSender.send(receiver, JSONObject.parseObject(json));
    }

}
