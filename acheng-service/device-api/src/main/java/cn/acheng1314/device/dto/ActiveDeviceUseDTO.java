package cn.acheng1314.device.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serializable;

@Data
@ApiModel("激活设备的使用状态切换")
public class ActiveDeviceUseDTO implements Serializable {

    @ApiModelProperty(required = true, value = "设备唯一识别标志", example = "A001")
    @NotNull(message = "设备信息不存在，请检查！")
    private String deviceTag;

    @ApiModelProperty(required = true, value = "设备使用状态", example = "false")
    @NotNull(message = "设备使用状态不存在，请检查！")
    private Boolean canUse;
}
