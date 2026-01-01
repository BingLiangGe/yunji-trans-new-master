package cn.acheng1314.operator.vo;

import cn.acheng1314.operator.constant.DiscountTypeEnum;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class VoiceMealRespVO implements Serializable {

    /**
     * 主键id
     */
    private Long id;

    /**
     * 区域id
     */
    private Integer regionId;

    /**
     * 渠道名称
     */
    private String regionName;

    /**
     * 语音包时长
     */
    private Integer time;

    /**
     * 有效时长(月)
     */
    private Integer timeLength;

    /**
     * 原价
     */
    private BigDecimal originalPrice;

    /**
     * 真实金额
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
     * 状态（true：可用，false：禁用）
     */
    private Boolean status;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;

}
