package cn.acheng1314.operator.dto;

import cn.acheng1314.operator.annotations.CheckEnumParam;
import cn.acheng1314.operator.constant.DiscountTypeEnum;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.math.BigDecimal;

@ApiModel("添加语音包套餐包装类")
@Data
public class AddVoiceMealDTO implements Serializable {

    /**
     * 渠道（区域id）
     */
    @ApiModelProperty(required = true, value = "渠道", example = "1")
    @NotNull(message = "渠道不能为空！")
    private Integer regionId;

    /**
     * 语音包时长(分钟)
     */
    @ApiModelProperty(required = true, value = "语音包时长", example = "20")
    @NotNull(message = "语音包时长不存在！请检查！")
    private Integer time;

    /**
     * 过期时长(月)
     */
    @ApiModelProperty(required = true, value = "过期时长", example = "1")
    @NotNull(message = "过期时长不存在！请检查！")
    private Integer timeLength;

    /**
     * 原价
     */
    @ApiModelProperty(required = true, value = "原价", example = "12.3")
    @NotNull(message = "原价不存在！请检查！")
    private BigDecimal originalPrice;

    /**
     * 折扣类型（DISCOUNT:折扣,REDUCE:直减,NONE:无）
     *
     * @see DiscountTypeEnum
     */
    @ApiModelProperty(required = true, value = "折扣类型", example = "DISCOUNT")
    @NotNull(message = "折扣类型不存在！请检查！")
    @CheckEnumParam(message = "折扣类型不合法！", clazz = DiscountTypeEnum.class)
    private String discountType;

    /**
     * 优惠详情（折扣：折，直减：元）
     */
    @ApiModelProperty(required = false, value = "优惠详情", example = "5")
    private BigDecimal discountDetail;

    /**
     * 状态（true：可用，false：禁用）lock.release(key);
     */
    @ApiModelProperty(required = true, value = "状态（true：可用，false：禁用）", example = "true")
    @NotNull(message = "状态不存在！请检查！")
    private Boolean status;
}
