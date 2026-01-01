package cn.acheng1314.im.entity;

import acheng1314.cn.util.SnowFlake;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 好友聊天消息缓存表
 */
@EqualsAndHashCode(callSuper = true)
@Data
@TableName("t_im_friend_chat_message")
public class FriendChatMessage extends Model<FriendChatMessage> implements Serializable {

    /**
     * 主键id
     */
    @TableId(value = "id", type = IdType.INPUT)
    private String id;

    /**
     * 消息
     */
    @TableField(value = "message")
    private String message;

    /**
     * 接收用户id
     */
    @TableField(value = "receiver")
    private String receiver;

    /**
     * 发送用户id
     */
    @TableField(value = "sender")
    private String sender;

    /**
     * 发送时间
     */
    @TableField(value = "send_time")
    private LocalDateTime sendTime;

    public static FriendChatMessage builder(String message, String receiver, String sender, LocalDateTime time) {
        FriendChatMessage friendChatMessage = new FriendChatMessage();
        friendChatMessage.setId(SnowFlake.nextStrId("FC"));
        friendChatMessage.setMessage(message);
        friendChatMessage.setSender(sender);
        friendChatMessage.setReceiver(receiver);
        friendChatMessage.setSendTime(time);
        return friendChatMessage;
    }
}
