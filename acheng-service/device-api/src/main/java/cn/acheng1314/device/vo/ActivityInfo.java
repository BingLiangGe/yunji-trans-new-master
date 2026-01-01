package cn.acheng1314.device.vo;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 活动信息
 */
@Data
public class ActivityInfo implements Serializable {

    /**
     * 活动类型
     * @see cn.acheng1314.operator.constant.DiscountTypeEnum
     */
    private String discountType;

    /**
     * 套餐优惠详情（折扣：折，直减：元）
     */
    private BigDecimal discountDetail;

}
