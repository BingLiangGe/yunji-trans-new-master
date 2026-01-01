package cn.acheng1314.device.dto.skydrive;

import cn.acheng1314.device.constant.SkydriveTypeEnum;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel("网盘余额退回包装类")
public class ReFoundSkydriveBalanceDTO implements Serializable {

    /**
     * 渠道
     */
    @ApiModelProperty(required = true, value = "设备唯一标识", example = "AF00001")
    @NotNull(message = "设备唯一标识不能为空！")
    private String deviceTag;

    /**
     * 区域id
     */
    @ApiModelProperty(required = true, value = "区域id", example = "1")
    @NotNull(message = "区域id不能为空！")
    private Integer regionId;

    /**
     * 网盘类型
     *
     * @see SkydriveTypeEnum
     */
    @ApiModelProperty(required = true, value = "网盘类型", example = "LOCAL")
    @NotNull(message = "网盘类型不能为空！")
    private String type;

    /**
     * 文件大小（kb）
     */
    @ApiModelProperty(required = true, value = "文件大小", example = "2356")
    @NotNull(message = "文件名不能为空！")
    private BigDecimal fileSize;
}
