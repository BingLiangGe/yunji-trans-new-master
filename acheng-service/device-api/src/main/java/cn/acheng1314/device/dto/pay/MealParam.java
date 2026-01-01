package cn.acheng1314.device.dto.pay;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 套餐信息
 */
@Data
public class MealParam implements Serializable {

    /**
     * 主键id
     */
    private Long id;

    /**
     * 套餐id
     */
    private Long mealId;

    /**
     * 渠道（区域id）
     */
    private Integer regionId;

    /**
     * 网盘容量(G),语音包时长(秒)
     */
    private Integer size;

    /**
     * 原价
     */
    private BigDecimal originalPrice;

    /**
     * 实际金额
     */
    private BigDecimal actualPrice;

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
     * 支付金额
     */
    private BigDecimal payAmt;

    /**
     * 状态（true：可用，false：禁用）
     */
    private Boolean status;

    /**
     * 资源类型
     * cn.acheng1314.operator.constant.DeviceResourcesEnum
     * VOICE("VOICE", "语音包"),
     * LOCAL("LOCAL", "归属地网盘"),
     * INTER("INTER", "国际网盘");
     */
    private String resourceType;

    /**
     * 针对网盘--过期时长(月)
     */
    private Integer timeLength;

    /**
     * 开通会员市场
     */
    private Integer vipTimes;

    /**
     * 云币数量
     */
    private BigDecimal coinNum;
}
