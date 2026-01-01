package cn.acheng1314.operator.vo;

import cn.acheng1314.operator.constant.DeviceResourcesEnum;
import cn.acheng1314.operator.constant.DiscountTypeEnum;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 优惠劵详细信息
 */
@Data
public class CouponDetailVO implements Serializable {

    /**
     * 优惠劵id
     */
    private Long couponId;

    /**
     * 折扣类型（DISCOUNT:折扣,REDUCE:直减）
     *
     * @see DiscountTypeEnum
     */
    private String discountType;

    /**
     * 优惠详情（折扣：折，直减：元）
     */
    private BigDecimal discountDetail;

    /**
     * 是否有使用限制：（0：否，1：是）
     */
    private Boolean useLimit;

    /**
     * 限制详情（满----元使用）
     */
    private BigDecimal limitDetail;

    /**
     * 是否特价叠加使用（0：否，1：是）
     */
    private Boolean isOverlayUse;

    /**
     * 资源类型
     * VOICE("VOICE", "语音包"),
     * LOCAL("LOCAL", "归属地网盘"),
     * INTER("INTER", "国际网盘");
     * 多选用；分号隔开
     *
     * @see DeviceResourcesEnum
     */
    private String resourcesType;

    /**
     * 过期时间类型
     * LONG_TERM：长期
     * SPECIFY_TIME：指定时间
     * EXPIRE_DATE：获取后有效天数
     *
     * @see cn.acheng1314.operator.constant.ExpireTypeEnum
     */
    private String expireType;

    /**
     * 过期时间字符串（长期为空，天数/指定时间（2020.05.07-2020.08-07））
     */
    private String expireTimeStr;

    /**
     * 开始时间（只针对指定时间）
     */
    private LocalDateTime beginTime;

    /**
     * 结束时间（只针对指定时间）
     */
    private LocalDateTime endTime;

    /**
     * 是否过期（1：是，0：否）
     */
    private Boolean isExpire;

    /**
     * 优惠劵状态（false：禁用，true：可用）
     */
    private Boolean status;

}
