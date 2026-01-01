package cn.acheng1314.device.dto;

import lombok.Data;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;

@Data
@Valid
public class QaDeviceReleaseSubDTO implements Serializable {


    /**
     * 设备ble
     */
    private String ble;

    /**
     * 设备ic
     */
    private String ic;

}
