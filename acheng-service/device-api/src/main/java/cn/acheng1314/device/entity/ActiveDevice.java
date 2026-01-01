package cn.acheng1314.device.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 激活设备
 */
@EqualsAndHashCode(callSuper = true)
@Data
@TableName("t_active_device")
public class ActiveDevice extends Model<ActiveDevice> {

    @TableId(value = "device_tag", type = IdType.INPUT)
    private String deviceTag;

    @TableField(value = "user_id")
    private Long userId;

    /**
     * 激活时间
     */
    @TableField(value = "active_time")
    private LocalDateTime activeTime;

    /**
     * 设备是否可用
     */
    @TableField(value = "can_use")
    private Boolean canUse;

    /**
     * 设备说明
     */
    @TableField(value = "remark")
    private String remark;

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
