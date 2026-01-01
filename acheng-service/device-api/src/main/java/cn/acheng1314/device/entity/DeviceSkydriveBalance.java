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
 * 设备网盘容量表
 */
@EqualsAndHashCode(callSuper = true)
@Data
@TableName(value = "t_device_skydrive_balance")
public class DeviceSkydriveBalance extends Model<DeviceSkydriveBalance> {
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 设备唯一标识
     */
    @TableField(value = "device_tag")
    private String deviceTag;

    /**
     * 网盘类型
     *
     * @see cn.acheng1314.device.constant.SkydriveTypeEnum
     */
    @TableField(value = "type")
    private String type;

    /**
     * 绑定账号
     */
    @TableField(value = "account")
    private String account;

    /**
     * 区域id
     */
    @TableField(value = "region_id")
    private Integer regionId;

    /**
     * 总容量（KB）
     */
    @TableField(value = "total_size")
    private BigDecimal totalSize;

    /**
     * 可用容量（KB）
     */
    @TableField(value = "available_size")
    private BigDecimal availableSize;

    /**
     * 已用容量（KB）
     */
    @TableField(value = "used_size")
    private BigDecimal usedSize;

    /**
     * 是否过期
     */
    @TableField(value = "is_expire")
    private Boolean isExpire;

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
     * @param deviceTag
     * @param regionId
     * @param size
     * @param type
     * @return
     */
    public static DeviceSkydriveBalance defaultBuilder(String deviceTag, Integer regionId, BigDecimal size, SkydriveTypeEnum type,LocalDateTime expireTime) {
        DeviceSkydriveBalance deviceSkydriveBalance = new DeviceSkydriveBalance();
        deviceSkydriveBalance.setType(type.getCode());
        deviceSkydriveBalance.setDeviceTag(deviceTag);
        deviceSkydriveBalance.setRegionId(regionId);
        deviceSkydriveBalance.setTotalSize(size);
        deviceSkydriveBalance.setAvailableSize(size);
        deviceSkydriveBalance.setExpireTime(expireTime);
        return deviceSkydriveBalance;
    }

}
