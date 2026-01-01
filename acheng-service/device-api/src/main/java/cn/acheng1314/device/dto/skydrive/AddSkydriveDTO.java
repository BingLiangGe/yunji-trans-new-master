package cn.acheng1314.device.dto.skydrive;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.math.BigDecimal;

@Data
@ApiModel("添加网盘购买记录包装信息")
public class AddSkydriveDTO {
    /**
     * 设备唯一标识
     */
    @ApiModelProperty(required = true, value = "设备唯一标识", example = "1")
    @NotNull(message = "设备唯一标识不存在！请检查！")
    private String deviceTag;

    /**
     * 网盘类型
     *
     * @see cn.acheng1314.device.constant.SkydriveTypeEnum
     */
    @ApiModelProperty(required = true, value = "网盘类型", example = "LOCAL")
    @NotNull(message = "网盘类型不能为空！")
    private String type;

    /**
     * 网盘套餐id
     */
    @ApiModelProperty(required = true, value = "网盘套餐id", example = "1")
    @NotNull(message = "网盘套餐不存在！请检查！")
    private Long skydriveMealId;
    /**
     * 活动ids
     */
    @ApiModelProperty(required = true, value = "活动ids", example = "1;2")
    private String activityIds;

    /**
     * 支付渠道
     */
    @ApiModelProperty(required = true, value = "支付渠道", example = "ALIPAY")
    @NotNull(message = "支付渠道不存在！请检查！")
    private String payChannel;

    /**
     * 支付订单id
     */
    @ApiModelProperty(required = true, value = "支付订单id", example = "1")
    @NotNull(message = "支付订单id不存在！请检查！")
    private Long payOrderId;

    /**
     * 实付金额
     */
    @ApiModelProperty(required = true, value = "实付金额", example = "20.3")
    @NotNull(message = "实付金额不存在！请检查！")
    private BigDecimal actualPrice;

    /**
     * 绑定账号
     */
    @ApiModelProperty(required = false, value = "绑定账号", example = "1123213")
    private String account;

}
