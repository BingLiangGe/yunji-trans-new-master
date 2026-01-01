package cn.acheng1314.device.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 设备信息
 */
@Data
@TableName("t_device")
public class Device implements Serializable {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 设备唯一标识符
     */
    @TableField(value = "tag")
    private String tag;

    @TableField(value = "sign_code")
    private String signCode;

    /**
     * 设备型号id
     */
    @TableField(value = "device_type_id")
    private Integer deviceTypeId;

    /**
     * 设备销售渠道ID
     */
    @TableField(value = "region_id")
    private Integer regionId;


    /**
     * 设备批号
     */
    @TableField(value = "lot_code")
    private String lotCode;

    /**
     * 设备激活状态
     */
    @TableField(value = "active_status")
    private Boolean activeStatus;

    /**
     * 设备入库时间
     */
    @TableField(value = "login_date")
    private LocalDateTime loginDate;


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

    /**
     * 更新时间
     */
    @TableField(value = "secret_key")
    private String SecretKey;

    /**
     * 激活时间
     */
    @TableField(value = "activity_time")
    private LocalDateTime activityTime;
}
