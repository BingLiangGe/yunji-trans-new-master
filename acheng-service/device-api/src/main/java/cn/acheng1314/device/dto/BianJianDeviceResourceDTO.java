package cn.acheng1314.device.dto;

import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
public class BianJianDeviceResourceDTO {

    @NotNull(message = "设备号不能为空")
    private String deviceId;

    @NotNull(message = "请选择类型")
    private Integer type;
}
