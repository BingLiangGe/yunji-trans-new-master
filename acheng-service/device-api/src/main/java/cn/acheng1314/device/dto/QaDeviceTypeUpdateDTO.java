package cn.acheng1314.device.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;

@Data
public class QaDeviceTypeUpdateDTO implements Serializable {


    /**
     * 类型id
     */
    @NotBlank(message = "id不能为空")
    private String id;

    /**
     * 设备类型名称
     */
    @NotBlank(message = "deviceTypeName不能为空")
    private String deviceTypeName;

    /**
     * 设备类型拥有多少个设备
     */
    @NotNull(message = "count不能为空")
    private Integer count;

}
