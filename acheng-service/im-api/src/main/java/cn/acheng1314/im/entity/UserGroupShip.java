package cn.acheng1314.im.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import lombok.*;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 用户与群聊关系表
 */
@EqualsAndHashCode(callSuper = true)
@Data
@TableName("t_im_user_group_ship")
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class UserGroupShip extends Model<UserGroupShip> implements Serializable {

    /**
     * 主键id
     */
    @TableId(value = "id", type = IdType.INPUT)
    private String id;

    /**
     * 用户id
     */
    @TableField(value = "user_id")
    private String userId;

    /**
     * 群聊id
     */
    @TableField(value = "group_id")
    private String groupId;

    /**
     * 加入群聊的时间
     */
    @TableField(value = "join_time")
    private LocalDateTime joinTime;

    /**
     * -1屏蔽，0-接收消息但不提醒，1-正常接收消息
     */
    @TableField(value = "status")
    private Integer status;

    /**
     * 0-普通成员，1-群主
     */
    @TableField(value = "power")
    private Boolean power;

}
