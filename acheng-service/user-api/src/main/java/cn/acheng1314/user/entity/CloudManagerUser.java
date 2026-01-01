package cn.acheng1314.user.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import lombok.*;

import java.time.LocalDateTime;

@EqualsAndHashCode(callSuper = true)
@Builder
@Data
@TableName("t_cloud_manager_user")
@AllArgsConstructor
@NoArgsConstructor
public class CloudManagerUser extends Model<CloudManagerUser> {

    @TableId(type = IdType.INPUT)
    private String id;

    @TableField("username")
    private String username;

    @TableField("country_code")
    private String countryCode;

    @TableField("user_account")
    private String userAccount;

    //普通用户性别，1 为男性，2 为女性
    @TableField("sex")
    private Integer sex;

    @TableField("password")
    private String password;

    @TableField("head_img_url")
    private String headImgUrl;

    @TableField("open_id")
    private String openId;

    @TableField("wechat_name")
    private String wechatName;

    @TableField("refresh_token")
    private String refreshToken;

    @TableField("create_time")
    private LocalDateTime createTime;

    @TableField("update_time")
    private LocalDateTime updateTime;

    @TableField("state")
    private Integer state;
}
