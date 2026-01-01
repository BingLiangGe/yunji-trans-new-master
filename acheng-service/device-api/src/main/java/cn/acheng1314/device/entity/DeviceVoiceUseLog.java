package cn.acheng1314.device.entity;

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
 * 设备语音使用记录
 */
@EqualsAndHashCode(callSuper = true)
@Data
@TableName(value = "t_device_voice_use_log")
public class DeviceVoiceUseLog extends Model<DeviceVoiceUseLog> {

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
     * 源语种名称
     */
    @TableField(value = "from_name")
    private String fromName;

    /**
     * 目标语种名称
     */
    @TableField(value = "to_name")
    private String toName;

    /**
     * 语音时长（秒）
     */
    @TableField(value = "voice_time")
    private BigDecimal voiceTime;

    /**
     * 操作类型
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
