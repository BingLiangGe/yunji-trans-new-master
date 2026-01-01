package cn.acheng1314.user.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@EqualsAndHashCode(callSuper = true)
@TableName(value = "t_user_backup")
@Data
public class UserBackup extends Model<UserBackup> {

    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField(value = "user_id")
    private Long userId;

    @TableField(value = "nick_name")
    private String nickName;

    @TableField(value = "password")
    private String password;

    @TableField(value = "sex")
    private Integer sex;

    @TableField(value = "mobile")
    private String mobile;

    /**
     * 渠道ID
     * @see cn.acheng1314.region.entity.Region
     */
    @TableField(value = "region_id")
    private Long regionId;

    /**
     * 是否为企业用户
     * @see cn.acheng1314.region.entity.Region
     */
    @TableField(value = "is_company")
    private Boolean isCompany;

    @TableField(value = "create_time")
    private LocalDateTime createTime;

    @TableField(value = "update_time")
    private LocalDateTime updateTime;

}
