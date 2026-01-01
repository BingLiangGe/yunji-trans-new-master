package cn.acheng1314.device.dto;

import io.swagger.annotations.ApiModel;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serializable;

@Data
@ApiModel("用户绑定、解绑设备请求包装")
public class DeviceUserDTO implements Serializable {

    @NotNull(message = "绑定或解绑设备需要对应用户信息！")
    private Long userId;

    @NotNull(message = "绑定或解绑设备需要对应设备信息！")
    private String deviceTag;

}
