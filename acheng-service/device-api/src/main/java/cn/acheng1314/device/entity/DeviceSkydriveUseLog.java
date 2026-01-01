package cn.acheng1314.device.entity;

import cn.acheng1314.device.constant.SkydriveTypeEnum;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 设备网盘使用记录
 */
@EqualsAndHashCode(callSuper = true)
@Data
@TableName(value = "t_device_skydrive_use_log")
public class DeviceSkydriveUseLog extends Model<DeviceSkydriveUseLog> {

    /**
     * 主键id
     */
    @TableId(value = "id", type = IdType.UUID)
    private String id;

    /**
     * 余额表id
     */
    @TableField(value = "balance_id")
    private Long balanceId;

    /**
     * 设备唯一标识
     */
    @TableField(value = "device_tag")
    private String deviceTag;

    /**
     * 文件名
     */
    @TableField(value = "file_name")
    private String fileName;

    /**
     * 文件类型
     */
    @TableField(value = "file_type")
    private String fileType;

    /**
     * 文件大小(KB)
     */
    @TableField(value = "file_size")
    private BigDecimal fileSize;

    /**
     * 语言
     */
    @TableField(value = "language")
    private String language;

    /**
     * 网盘类型
     *
     * @see SkydriveTypeEnum
     */
    @TableField(value = "skydrive_type")
    private String skydriveType;

    /**
     * 操作类型
     *
     * @see cn.acheng1314.device.constant.BalanceOperationEnum
     */
    @TableField(value = "operation")
    private String operation;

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
