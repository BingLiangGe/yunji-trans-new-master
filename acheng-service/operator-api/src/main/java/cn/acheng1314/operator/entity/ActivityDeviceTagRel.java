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
 * 活动设备关联表
 */
@EqualsAndHashCode(callSuper = true)
@Data
@TableName(value = "t_activity_device_tag_rel")
public class ActivityDeviceTagRel extends Model<ActivityDeviceTagRel> {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 活动id
     */
    @TableField(value = "activity_id")
    private Long activityId;

    /**
     * 设备编号
     */
    @TableField(value = "device_tag")
    private String deviceTag;

    /**
     * 是否过期（false：否，true：是）
     */
    @TableField(value = "is_expire")
    private Boolean isExpire;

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
