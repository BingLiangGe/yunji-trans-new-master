package cn.acheng1314.device.vo;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 网盘余额信息
 */
@Data
public class SkyDriveBalanceModel implements Serializable {

    /**
     * 网盘类型
     *
     * @see cn.acheng1314.device.constant.SkydriveTypeEnum
     */
    private String type;

    /**
     * 绑定账号
     */
    private String account;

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
     * 过期时间
     */
    private LocalDateTime expireTime;


}
