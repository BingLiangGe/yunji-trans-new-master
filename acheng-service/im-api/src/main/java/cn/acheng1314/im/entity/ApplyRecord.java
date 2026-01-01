package cn.acheng1314.im.entity;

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
 * 好友申请记录表
 */
@EqualsAndHashCode(callSuper = true)
@Data
@TableName("t_im_apply_record")
public class ApplyRecord extends Model<ApplyRecord> implements Serializable {

    /**
     * id
     */
    @TableId(value = "id", type = IdType.INPUT)
    private String id;

    /**
     * 发送申请的用户id
     */
    @TableField(value = "sender")
    private String sender;

    /**
     * 接收申请消息的用户id
     */
    @TableField(value = "receiver")
    private String receiver;

    /**
     * 群聊id 如果是群聊邀请，则该id有值
     */
    @TableField(value = "group_id")
    private String groupId;

    /**
     * 事件类型 FRIEND_APPLY-好友申请，GROUP_APPLY-群聊申请
     */
    @TableField(value = "event_type")
    private String eventType;

    /**
     * -1 拒绝，0-未处理，1-同意
     */
    @TableField(value = "status")
    private Integer status;

    /**
     * 创建时间
     */
    @TableField(value = "create_time")
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    @TableField(value = "update_time")
    private LocalDateTime updateTime;

}
