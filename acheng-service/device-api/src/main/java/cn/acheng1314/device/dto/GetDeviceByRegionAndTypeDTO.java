package cn.acheng1314.device.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.List;

@Data
@ApiModel("根据渠道和设备类型查询设备信息包装")
public class GetDeviceByRegionAndTypeDTO implements Serializable {

    @ApiModelProperty(required = true, value = "渠道ID", example = "1")
    @NotNull(message = "渠道信息不存在！请检查！")
    private Integer regionId;

    @ApiModelProperty(required = true, value = "设备类型ID列表", example = "[1,2,3,4]")
    @NotNull(message = "设备类型信息不存在！请检查！")
    private List<Integer> deviceTypeIds;

}
