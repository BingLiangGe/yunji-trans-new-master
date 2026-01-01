package cn.acheng1314.im.message;

import cn.acheng1314.im.enums.EventTypeEnum;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 通知类消息
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class NoticeMessage extends BaseMessage {

    /**
     * 发送人，如果event是群通知，则发送人为群id，如果event是好友通知，则发送人为用户id
     */
    private String sender;

    /**
     * 如果是发送群通知，则会标记群id给接收者
     */
    private String groupId;

    /**
     * 发送通知的时间
     */
    private LocalDateTime time;

    /**
     * 发送通知的时间
     */
    private String msg;

    /**
     * 通知组装
     *
     * @param event  消息事件
     * @param sender 推送人id
     * @return
     */
    public static NoticeMessage withFriend(EventTypeEnum event, String sender) {
        NoticeMessage noticeMessage = new NoticeMessage();
        noticeMessage.setEvent(event.name());
        noticeMessage.setSender(sender);
        noticeMessage.setTime(LocalDateTime.now());
        return noticeMessage;
    }

    /**
     * 群聊天消息组装
     *
     * @param event   通知事件
     * @param sender  推送人
     * @param groupId 群聊id
     * @return
     */
    public static NoticeMessage withGroup(EventTypeEnum event, String sender, String groupId) {
        NoticeMessage noticeMessage = withFriend(event, sender);
        noticeMessage.setGroupId(groupId);
        return noticeMessage;
    }

}
