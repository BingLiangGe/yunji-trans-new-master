package cn.acheng1314.device.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@ApiModel("设备修改实体")
public class UpdateDeviceDTO implements Serializable {

    @ApiModelProperty(required = false, value = "设备ID，创建设备的时候为空，", example = "1")
    @NotNull(message = "未找到设备信息！")
    private Long id;

    /**
     * 设备型号id
     */
    @ApiModelProperty(required = true, value = "设备类型ID", example = "99")
    @NotNull(message = "设备类型不能为空！")
    private Integer deviceTypeId;

    /**
     * 设备批号
     */
    @ApiModelProperty(required = true, value = "设备批号", example = "F20200202")
    @NotNull(message = "设备批号不能为空！")
    private String lotCode;

    /**
     * 设备入库时间
     */
    @ApiModelProperty(required = false, value = "设备入库时间", example = "2020-03-11 22:53:23")
    private LocalDateTime loginDate;

}
