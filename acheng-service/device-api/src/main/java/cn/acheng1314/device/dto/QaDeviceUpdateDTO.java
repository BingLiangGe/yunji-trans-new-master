package cn.acheng1314.device.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;

@Data
public class QaDeviceUpdateDTO implements Serializable {

    /**
     * 设备id
     */
    @NotNull(message = "设备id不能为空")
    private Long id;

    /**
     * 设备ble
     */
    @NotBlank(message = "设备ble不能为空")
    private String ble;

}
