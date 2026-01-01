package cn.acheng1314.device.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serializable;

@Data
@ApiModel("设备渠道信息修改包装！")
public class DeviceRegionDTO implements Serializable {

    @ApiModelProperty(required = true, value = "渠道id", example = "98")
    @NotNull(message = "渠道信息不存在！")
    private Integer regionId;

    @NotNull(message = "设备信息不存在！")
    @ApiModelProperty(required = true, value = "设备唯一标志", example = "99")
    private Long deviceId;
}
