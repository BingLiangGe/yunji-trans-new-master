package cn.acheng1314.device.vo;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
public class BuyInfoVO implements Serializable {

    private Long id;

    /**
     * 设备唯一标识
     */
    private String deviceTag;

    /**
     * 渠道（区域id）
     */
    private Integer regionId;

    /**
     * 优惠劵id
     */
    private String couponIds;

    /**
     * 支付渠道
     */
    private String payChannel;

    /**
     * 支付订单id
     */
    private Long payOrderId;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
}
