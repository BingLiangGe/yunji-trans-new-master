package cn.acheng1314.device.vo;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 查询网盘购买记录
 */
@Data
public class SkydriveBuyDetail implements Serializable {

    private Long id;

    /**
     * 网盘类型
     *
     * @see cn.acheng1314.device.constant.SkydriveTypeEnum
     */
    private String type;

    /**
     * 设备唯一标识
     */
    private String deviceTag;

    /**
     * 区域id
     */
    private Integer regionId;

    /**
     * 区域名称
     */
    private String regionName;

    /**
     * 容量 （G）
     */
    private Integer size;

    /**
     * 时长(月)
     */
    private Integer timeLength;

    /**
     * 原价
     */
    private BigDecimal originalPrice;

    /**
     * 套餐实际金额
     */
    private BigDecimal mealActualPrice;

    /**
     * 套餐折扣类型（DISCOUNT:折扣,REDUCE:直减）
     *
     * @see DiscountTypeEnum
     */
    private String mealDiscountType;

    /**
     * 套餐优惠详情（折扣：折，直减：元）
     */
    private BigDecimal mealDiscountDetail;

    /**
     * 实际金额
     */
    private BigDecimal actualPrice;

    /**
     * 活动优惠信息
     */
    private List<ActivityInfo> activityInfoList;

    /**
     * 支付渠道
     *
     * @see cn.acheng1314.device.constant.PayChannelEnum
     */
    private String payChannel;

    /**
     * 支付订单id
     */
    private Long payOrderId;

    private String activityIds;

    /**
     * 网盘套餐id
     */
    private Long skydriveMealId;

    /**
     * 支付订单号
     */
    private String orderNo;

    /**
     * 支付状态
     * NOT_PAY(0, "待支付"),
     * PAY_ING(1, "支付中"),
     * PAY_SUCCESS(2, "支付成功"),
     * PAY_FAIL(3, "支付失败");
     */
    private Integer payStatus;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
}
