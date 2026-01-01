package cn.acheng1314.device.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * 设备激活控制器
 */
@Data
@ApiModel
public class DoDeviceActiveDTO implements Serializable {

    @ApiModelProperty(required = true, value = "设备唯一tag", example = "AA99001")
    @NotNull(message = "设备唯一标志不能为空！")
    private String deviceTag;

    private String deviceSecretKey;

    public DoDeviceActiveDTO() {
    }
}
