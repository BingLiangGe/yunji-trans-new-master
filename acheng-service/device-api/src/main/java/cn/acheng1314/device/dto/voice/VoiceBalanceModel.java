package cn.acheng1314.device.dto.voice;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 语音包余额信息
 */
@Data
public class VoiceBalanceModel implements Serializable {
    /**
     * 渠道(区域id)
     */
    private Integer regionId;

    /**
     * 渠道名称
     */
    private String regionName;

    /**
     * 绑定账号
     */
    private String account;

    /**
     * 总时长（秒）
     */
    private BigDecimal totalTime;

    /**
     * 可用时长（秒）
     */
    private BigDecimal availableTime;

    /**
     * 已用时长（秒）
     */
    private BigDecimal usedTime;


}
