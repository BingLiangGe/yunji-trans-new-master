package cn.acheng1314.device.vo;

import io.swagger.annotations.ApiModel;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@ApiModel("分页查询语音余额包装类")
public class DeviceVoiceBalancePageVo implements Serializable {
    private Long id;

    /**
     * 设备唯一标识
     */
    private String deviceTag;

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

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;

}
