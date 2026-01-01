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
 * 设备语音时长表
 */
@EqualsAndHashCode(callSuper = true)
@Data
@TableName(value = "t_device_voice_balance")
public class DeviceVoiceBalance extends Model<DeviceVoiceBalance> {
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 设备唯一标识
     */
    @TableField(value = "device_tag")
    private String deviceTag;

    /**
     * 渠道(区域id)
     */
    @TableField(value = "region_id")
    private Integer regionId;

    /**
     * 绑定账号
     */
    @TableField(value = "account")
    private String account;

    /**
     * 总时长（秒）
     */
    @TableField(value = "total_time")
    private BigDecimal totalTime;

    /**
     * 可用时长（秒）
     */
    @TableField(value = "available_time")
    private BigDecimal availableTime;

    /**
     * 已用时长（秒）
     */
    @TableField(value = "used_time")
    private BigDecimal usedTime;

    /**
     * 是否过期(0:否，1：是)
     */
    @TableField(value = "is_expire")
    private Boolean isExpire;

    /**
     * 是否赠送（0：否，1：是）
     */
    @TableField(value = "is_give")
    private Boolean isGive;

    /**
     * 过期时间
     */
    @TableField(value = "expire_time")
    private LocalDateTime expireTime;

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
     * 封装参数
     *
     * @param deviceTag 设备编号
     * @param regionId  区域id
     * @param voiceTime 语音时长
     * @param expireTime 过期时间
     * @param isGive 是否赠送
     * @return
     */
    public static DeviceVoiceBalance defaultBuilder(String deviceTag, Integer regionId, BigDecimal voiceTime,LocalDateTime expireTime,Boolean isGive) {
        DeviceVoiceBalance deviceVoiceBalance = new DeviceVoiceBalance();
        deviceVoiceBalance.setDeviceTag(deviceTag);
        deviceVoiceBalance.setRegionId(regionId);
        deviceVoiceBalance.setTotalTime(voiceTime);
        deviceVoiceBalance.setAvailableTime(voiceTime);
        deviceVoiceBalance.setExpireTime(expireTime);
        deviceVoiceBalance.setIsExpire(Boolean.FALSE);
        deviceVoiceBalance.setIsGive(isGive);
        return deviceVoiceBalance;
    }
}
