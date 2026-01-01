package cn.acheng1314.operator.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 活动设备类型关联表
 */
@EqualsAndHashCode(callSuper = true)
@Data
@TableName(value = "t_activity_device_type_rel")
public class ActivityDeviceTypeRel extends Model<ActivityDeviceTypeRel> {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 活动id
     */
    @TableField(value = "activity_id")
    private Long activityId;

    /**
     * 设备是否激活状态（0：否，1：是）
     */
    @TableField(value = "device_is_activate")
    private Boolean deviceIsActivate;

    /**
     * 是否过期（false：否，true：是）
     */
    @TableField(value = "is_expire")
    private Boolean isExpire;

    /**
     * 设备类型id
     */
    @TableField(value = "device_type_id")
    private Integer deviceTypeId;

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
