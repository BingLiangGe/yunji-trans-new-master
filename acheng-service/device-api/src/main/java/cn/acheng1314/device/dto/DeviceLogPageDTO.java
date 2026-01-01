package cn.acheng1314.device.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serializable;

@Data
@ApiModel("设备日志分页查询包装")
public class DeviceLogPageDTO implements Serializable {

    @ApiModelProperty(required = false, value = "设备tag", example = "A001")
    private String deviceTag;

    @ApiModelProperty(required = false, value = "是否锁定", example = "true")
    private Boolean isLock;

    @ApiModelProperty(required = true, value = "每页条数", example = "15")
    @NotNull(message = "列表查询必须有每页条数！")
    private Long pageSize;

    @ApiModelProperty(required = true, value = "页码", example = "1")
    @NotNull(message = "列表查询必须有页码！")
    private Long pageNum;
}
