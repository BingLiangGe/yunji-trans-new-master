package cn.acheng1314.device.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@ApiModel("激活设备列表查询包装")
public class ActiveDevicePageDTO implements Serializable {

    @ApiModelProperty(required = true, value = "每页条数", example = "15")
    @NotNull(message = "列表查询必须有每页条数！")
    private Long pageSize;

    @ApiModelProperty(required = true, value = "页码", example = "1")
    @NotNull(message = "列表查询必须有页码！")
    private Long pageNum;

    @ApiModelProperty(required = true, value = "渠道id", example = "999")
    private Integer regionId;

    @ApiModelProperty(required = true, value = "设备类型id", example = "999")
    private Integer deviceTypeId;

    @ApiModelProperty(required = true, value = "设备标识符", example = "999")
    private String tag;

    /**
     * 设备批号
     */
    @ApiModelProperty(required = true, value = "设备批号", example = "F20200202")
    private String lotCode;


    @ApiModelProperty(required = true, value = "当前绑定账号", example = "18976960000")
    private String mobile;


    @ApiModelProperty(required = true, value = "当前绑定账号Id", example = "1")
    private Long userId;

    /**
     * 是否可用
     */
    @ApiModelProperty(required = true, value = "是否可用", example = "true")
    private Boolean canUse;

    /**
     * 设备入库时间
     */
    @ApiModelProperty(required = false, value = "设备激活时间", example = "2020-03-11 22:53:23")
    private LocalDateTime lastRegDate;

    /**
     * 设备入库时间
     */
    @ApiModelProperty(required = false, value = "设备激活时间", example = "2020-03-11 22:53:23")
    private LocalDateTime nextRegDate;

}
