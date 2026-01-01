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
 * 群聊消息离线缓存中间表
 */
@EqualsAndHashCode(callSuper = true)
@Data
@TableName("t_im_group_chat_message")
public class GroupChatMessage extends Model<GroupChatMessage> implements Serializable {

    /**
     * 主键id
     */
    @TableId(value = "id", type = IdType.INPUT)
    private String id;

    /**
     * 群聊id
     */
    @TableField(value = "group_id")
    private String groupId;

    /**
     * 发送用户id
     */
    @TableField(value = "sender")
    private String sender;

    /**
     * 消息内容
     */
    @TableField(value = "message")
    private String message;

    /**
     * 发送时间
     */
    @TableField(value = "send_time")
    private LocalDateTime sendTime;

    /**
     * 构建方法
     *
     * @param message 发送的消息
     * @param sender  发送消息的人
     * @param groupId 群聊id
     * @param time    发送消息的时间
     * @return
     */
    public static GroupChatMessage builder(String message, String sender, String groupId, LocalDateTime time) {
        GroupChatMessage groupChatMessage = new GroupChatMessage();
        groupChatMessage.setId(SnowFlake.nextStrId("GC"));
        groupChatMessage.setMessage(message);
        groupChatMessage.setSender(sender);
        groupChatMessage.setGroupId(groupId);
        groupChatMessage.setSendTime(time);
        return groupChatMessage;
    }
}
