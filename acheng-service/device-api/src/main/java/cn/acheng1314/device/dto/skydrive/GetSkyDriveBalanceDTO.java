package cn.acheng1314.device.dto.skydrive;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;
import java.io.Serializable;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel("查询语音包余额包装")
public class GetSkyDriveBalanceDTO implements Serializable {

    @ApiModelProperty(required = true, value = "设备唯一标识", example = "1")
    @NotNull(message = "设备唯一标识不能为空")
    private String deviceTag;

    @ApiModelProperty(required = true, value = "渠道", example = "1")
    @NotNull(message = "区域id不能为空！")
    private Integer regionId;

    /**
     * 网盘类型
     *
     * @see cn.acheng1314.device.constant.SkydriveTypeEnum
     */
    @ApiModelProperty(required = true, value = "网盘类型", example = "LOCAL")
    @NotNull(message = "网盘类型")
    private String type;
}
