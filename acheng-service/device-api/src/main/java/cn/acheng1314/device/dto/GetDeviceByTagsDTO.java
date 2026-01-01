package cn.acheng1314.device.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.List;

/**
 * 根据设备编号获取设备信息
 */
@Data
@AllArgsConstructor
public class GetDeviceByTagsDTO implements Serializable {

    @ApiModelProperty(required = true, value = "设备编号集合", example = "[1,2,3,4]")
    @NotNull(message = "设备编号必须存在！")
    private List<String> deviceTags;

    public GetDeviceByTagsDTO() {
    }
}
