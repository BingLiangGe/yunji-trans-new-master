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
 * 用户
 */
@EqualsAndHashCode(callSuper = true)
@Data
@TableName("t_im_user_info")
public class UserInfo extends Model<UserInfo> implements Serializable {

    /**
     * 用户id
     */
    @TableId(value = "id", type = IdType.INPUT)
    private String id;

    /**
     * 真实姓名
     */
    @TableField(value = "name")
    private String name;

    /**
     * 账号
     */
    @TableField(value = "account")
    private String account;

    /**
     * 密码
     */
    @TableField(value = "password")
    private String password;

    /**
     * 性别 1-男，2-女
     */
    @TableField(value = "gender")
    private Integer gender;

    /**
     * 绑定手机号
     */
    @TableField(value = "phone")
    private String phone;

    /**
     * 绑定邮箱
     */
    @TableField(value = "email")
    private String email;

    /**
     * 用户昵称（网名）
     */
    @TableField(value = "nick_name")
    private String nickName;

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
