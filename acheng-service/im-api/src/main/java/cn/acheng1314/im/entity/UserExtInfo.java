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
 * 用户扩展信息表
 */
@EqualsAndHashCode(callSuper = true)
@Data
@TableName("t_im_user_ext_info")
public class UserExtInfo extends Model<UserExtInfo> implements Serializable {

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
     * 最后上线时间
     */
    @TableField(value = "last_online_time")
    private LocalDateTime lastOnlineTime;

    /**
     * 用户头像
     */
    @TableField(value = "head_pic_url")
    private String headPicUrl;

    /**
     * 用户签名
     */
    @TableField(value = "signature")
    private String signature;

}
