package cn.acheng1314.device.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.List;


@Data
@ApiModel("删除设备类型实体包装")
public class DelDeviceTypeDTO implements Serializable {

    @ApiModelProperty(required = true, value = "设备类型ID集合", example = "[1,2,3,4]")
    @NotNull(message = "设备类型id必须存在！")
    private List<Integer> ids;

}
