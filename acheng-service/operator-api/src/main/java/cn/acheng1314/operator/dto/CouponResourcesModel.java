package cn.acheng1314.operator.dto;

import cn.acheng1314.operator.annotations.CheckEnumParam;
import cn.acheng1314.operator.annotations.CheckExpireTime;
import cn.acheng1314.operator.constant.DiscountTypeEnum;
import cn.acheng1314.operator.constant.ExpireTypeEnum;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 优惠劵资源请求参数
 */
@Data
public class CouponResourcesModel implements Serializable {

    /**
     * 设备资源类型
     * VOICE("VOICE", "语音包"),
     * LOCAL("LOCAL", "归属地网盘"),
     * INTER("INTER", "国际网盘");
     *
     * @see cn.acheng1314.operator.constant.DeviceResourcesEnum
     */
    private String resourcesTypes;

    /**
     * 折扣类型（DISCOUNT:折扣,REDUCE:直减）
     *
     * @see DiscountTypeEnum
     */
    @CheckEnumParam(message = "折扣类型不合法", clazz = DiscountTypeEnum.class)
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
     * 过期时间类型
     * LONG_TERM：长期
     * SPECIFY_TIME：指定时间
     * EXPIRE_DATE：获取后有效天数
     *
     * @see cn.acheng1314.operator.constant.ExpireTypeEnum
     */
    @CheckEnumParam(message = "过期时间类型不合法", clazz = ExpireTypeEnum.class)
    private String expireType;

    /**
     * 过期时间字符串（长期为空，天数/指定时间（2020.05.07-2020.08-07））
     */
    @CheckExpireTime
    private String expireTimeStr;

}
