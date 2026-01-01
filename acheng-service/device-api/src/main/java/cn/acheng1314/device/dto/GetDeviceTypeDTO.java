package cn.acheng1314.device.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.List;

/**
 * 根据类型id查询设备类型包装类
 */
@Data
@AllArgsConstructor
public class GetDeviceTypeDTO implements Serializable {

    @ApiModelProperty(required = true, value = "设备类型ID集合", example = "[1,2,3,4]")
    @NotNull(message = "设备类型id必须存在！")
    private List<Integer> ids;

    public GetDeviceTypeDTO() {
    }
}
