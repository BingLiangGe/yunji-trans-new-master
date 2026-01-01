package cn.acheng1314.device.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.List;

@Data
@ApiModel("根据渠道查询设备信息包装")
@AllArgsConstructor
public class GetDeviceByRegionDTO implements Serializable {

    @ApiModelProperty(required = true, value = "渠道ID列表", example = "[1,2,3,4]")
    @NotNull(message = "渠道信息不存在！请检查！")
    private List<Integer> regionIds;


    public GetDeviceByRegionDTO() {
    }
}
