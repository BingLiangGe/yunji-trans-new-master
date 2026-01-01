package cn.acheng1314.device.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@ApiModel("设备入库实体")
public class DeviceDTO implements Serializable {

    @ApiModelProperty(required = false, value = "设备ID，创建设备的时候为空，", example = "1")
    private Long id;

    @ApiModelProperty(required = true, value = "设备标签，唯一识别符", example = "AA99001")
    @NotNull(message = "设备识别标识不能为空！")
    private String tag;

//    @NotBlank(message = "签名code不能为空")
    private String signCode;

    /**
     * 设备型号id
     */
    @ApiModelProperty(required = true, value = "设备类型ID", example = "99")
    @NotNull(message = "设备类型不能为空！")
    private Integer deviceTypeId;

    /**
     * 设备销售渠道ID
     */
    @ApiModelProperty(required = true, value = "区域ID", example = "99")
    @NotNull(message = "区域信息不能为空！")
    private Integer regionId;

    /**
     * 设备批号
     */
    @ApiModelProperty(required = true, value = "设备批号", example = "F20200202")
    @NotNull(message = "设备批号不能为空！")
    private String lotCode;

    /**
     * 设备激活状态
     */
    @ApiModelProperty(required = true, value = "设备激活状态", example = "false")
    private Boolean activeStatus = Boolean.FALSE;

    /**
     * 设备入库时间
     */
    @ApiModelProperty(required = false, value = "设备入库时间", example = "2020-03-11 22:53:23")
    private LocalDateTime loginDate = LocalDateTime.now();

    /**
     * 设备说明
     */
    @ApiModelProperty(required = false, value = "设备描述", example = "设备描述信息")
    private String remark;
}
