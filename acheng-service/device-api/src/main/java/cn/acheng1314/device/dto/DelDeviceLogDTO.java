package cn.acheng1314.device.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.List;

@Data
@ApiModel("删除设备日志实体包装")
public class DelDeviceLogDTO implements Serializable {

    @ApiModelProperty(required = true, value = "日志ID集合", example = "[1,2,3,4]")
    @NotNull(message = "设备id必须存在！")
    private List<String> logIds;

}