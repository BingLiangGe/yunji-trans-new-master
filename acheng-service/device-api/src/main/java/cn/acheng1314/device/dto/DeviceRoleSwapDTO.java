package cn.acheng1314.device.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.io.Serializable;

/**
 * @author snh
 * @description: TODO
 * @date 2022/4/16
 */
@Data
public class DeviceRoleSwapDTO implements Serializable {

    /**
     * 交换后的主机设备号
     */
    @NotBlank(message = "主机设备号不能为空")
    private String masterDevice;

    /**
     * 交换后的客机设备号
     */
    @NotBlank(message = "客机设备号不能为空")
    private String slaveDevice;

}
