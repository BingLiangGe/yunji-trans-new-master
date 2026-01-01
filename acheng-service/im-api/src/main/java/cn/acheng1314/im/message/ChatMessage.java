package cn.acheng1314.im.message;

import cn.acheng1314.im.enums.EventTypeEnum;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.time.LocalDateTime;

@EqualsAndHashCode(callSuper = true)
@Data
public class ChatMessage extends BaseMessage implements Serializable {

    /**
     * 发送人，如果event是群聊消息，则发送人为群id，如果event是好友消息，则发送人为用户id
     */
    private String sender;

    /**
     * 如果是发送群消息，则会标记群id给接收者
     */
    private String groupId;

    /**
     * 发送过来的消息
     */
    private String message;

    /**
     * 发送消息的时间
     */
    private LocalDateTime time;

    /**
     * 好友聊天消息组装
     *
     * @param event   消息事件
     * @param sender  推送人id
     * @param message 消息
     * @return
     */
    public static ChatMessage withFriend(EventTypeEnum event, String sender, String message, LocalDateTime sendTime) {
        ChatMessage chatMessage = new ChatMessage();
        chatMessage.setEvent(event.name());
        chatMessage.setMessage(message);
        chatMessage.setSender(sender);
        chatMessage.setTime(sendTime);
        return chatMessage;
    }

    /**
     * 群聊天消息组装
     *
     * @param event   消息事件
     * @param sender  推送人
     * @param groupId 群聊id
     * @param message 消息
     * @return
     */
    public static ChatMessage withGroup(EventTypeEnum event, String sender, String groupId, String message, LocalDateTime sendTime) {
        ChatMessage chatMessage = withFriend(event, sender, message, sendTime);
        chatMessage.setGroupId(groupId);
        return chatMessage;
    }
}
