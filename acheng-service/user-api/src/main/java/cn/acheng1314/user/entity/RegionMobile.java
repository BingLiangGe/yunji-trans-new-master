package cn.acheng1314.user.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 渠道绑定手机号
 */
@Data
@TableName("t_region_mobile")
public class RegionMobile extends Model<RegionMobile> {

    @TableId(type = IdType.AUTO)
    private Integer id;

    //手机号
    @TableField("mobile")
    private String mobile;

    //渠道id
    @TableField("region_id")
    private Integer regionId;

    //是否禁用 0：false 1：true
    @TableField("disable_status")
    private Integer disableStatus;

    @TableField("create_time")
    private LocalDateTime createTime;

    @TableField("update_time")
    private LocalDateTime updateTime;
}
