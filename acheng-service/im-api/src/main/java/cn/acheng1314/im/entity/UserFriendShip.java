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
 * 好友配对关系表
 */
@EqualsAndHashCode(callSuper = true)
@Data
@TableName("t_im_user_friend_ship")
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class UserFriendShip extends Model<UserFriendShip> implements Serializable {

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
     * 好友用户id
     */
    @TableField(value = "friend_id")
    private String friendId;

    /**
     * 好友备注
     */
    @TableField(value = "nick_name")
    private String nickName;

    /**
     * 配对码
     */
    @TableField(value = "user_pairing_code")
    private String userPairingCode;

    /**
     * 状态 (0)-拉黑 (1)-正常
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
