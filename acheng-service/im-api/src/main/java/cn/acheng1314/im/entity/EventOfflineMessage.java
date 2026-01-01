package cn.acheng1314.im.entity;

import acheng1314.cn.util.SnowFlake;
import cn.acheng1314.im.message.BaseMessage;
import com.alibaba.fastjson.JSON;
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
 * 离线事件消息消息表
 */
@EqualsAndHashCode(callSuper = true)
@Data
@TableName("t_im_event_offline_message")
public class EventOfflineMessage extends Model<EventOfflineMessage> implements Serializable {

    /**
     * 主键id
     */
    @TableId(value = "id", type = IdType.INPUT)
    private String id;

    /**
     * 事件标识
     */
    @TableField(value = "event_code")
    private String eventCode;

    /**
     * 接收事件消息的用户id
     */
    @TableField(value = "receiver")
    private String receiver;


    /**
     * 推送的事件消息体JSON
     */
    @TableField(value = "message")
    private String message;

    /**
     * 创建时间
     */
    @TableField(value = "create_time")
    private LocalDateTime createTime;

    /**
     * 接收事件时间
     */
    @TableField(value = "receive_time")
    private LocalDateTime receiveTime;

    /**
     * 0-未接收，1-已经接收
     */
    @TableField(value = "status")
    private Boolean status;

    /**
     * 构建方法
     *
     * @param eventType
     * @param message
     * @param receiver
     * @return
     */
    public static EventOfflineMessage builder(BaseMessage message, String receiver) {
        EventOfflineMessage eventOfflineMessage = new EventOfflineMessage();
        eventOfflineMessage.setReceiver(receiver);
        eventOfflineMessage.setEventCode(message.getEvent());
        eventOfflineMessage.setId(SnowFlake.nextStrId("EO"));
        eventOfflineMessage.setMessage(JSON.toJSONString(message));
        return eventOfflineMessage;
    }


}
