package cn.acheng1314.device.vo;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 默认余量信息
 */
@Data
public class DefaultBalanceVO implements Serializable {

    /**
     * 默认网盘容量
     */
    private BigDecimal skyDriveDefaultSize;

    /**
     * 默认语音包时长
     */
    private BigDecimal voiceDefaultTime;

    /**
     * 网盘过期时间
     */
    private LocalDateTime skydriverExpireTime;

    /**
     * 语音过期时间
     */
    private LocalDateTime voiceExpireTime;
}
