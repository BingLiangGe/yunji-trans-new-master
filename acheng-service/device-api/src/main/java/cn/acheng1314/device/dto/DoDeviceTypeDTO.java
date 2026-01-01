package cn.acheng1314.device.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * 设备类型
 */
@Data
@ApiModel
@AllArgsConstructor
@Builder
public class DoDeviceTypeDTO implements Serializable {

    @ApiModelProperty(required = true, value = "设备唯一tag", example = "AA99001")
    @NotNull(message = "设备唯一标志不能为空！")
    private String deviceTag;

    public DoDeviceTypeDTO() {
    }
}
