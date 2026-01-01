package cn.acheng1314.device.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serializable;

@Data
@ApiModel("初始化设备包装信息")
public class InitDeviceDTO implements Serializable {

    @ApiModelProperty(required = true, value = "设备唯一识别标志", example = "AA9899")
    @NotNull(message = "设备唯一识别标志")
    private String tag;

    @NotNull(message = "设备当前位置的IP")
    private String ip;

    @ApiModelProperty(required = false, value = "国家简称", example = "CN")
    private String countryCode;
}
