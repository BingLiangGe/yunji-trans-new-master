package cn.acheng1314.device.vo;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 设备网盘余额包装类
 */
@Data
public class DeviceSkydriveBalanceVo implements Serializable {

    private Long id;

    /**
     * 设备唯一标识
     */
    private String deviceTag;

    /**
     * 绑定账号
     */
    private String account;

    /**
     * 网盘类型
     *
     * @see cn.acheng1314.device.constant.SkydriveTypeEnum
     */
    private String type;

    /**
     * 区域id
     */
    private Integer regionId;

    /**
     * 区域名称
     */
    private String regionName;

    /**
     * 总容量（KB）
     */
    private BigDecimal totalSize;

    /**
     * 可用容量（KB）
     */
    private BigDecimal availableSize;

    /**
     * 已用容量（KB）
     */
    private BigDecimal usedSize;

    /**
     * 是否过期
     */
    private Boolean isExpire;

    /**
     * 剩余天数
     */
    private Long surplusDays;

    /**
     * 过期时间
     */
    private LocalDateTime expireTime;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
}
