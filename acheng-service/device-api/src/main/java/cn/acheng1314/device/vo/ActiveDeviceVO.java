package cn.acheng1314.device.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@ApiModel("激活设备分页查询返回信息")
public class ActiveDeviceVO implements Serializable {

    @ApiModelProperty(required = true, value = "设备唯一识别标志", example = "AA99001")
    private String tag;

    @ApiModelProperty(required = true, value = "渠道id", example = "999")
    private Integer regionId;

    @ApiModelProperty(required = true, value = "渠道名称", example = "渠道999")
    private String regionName;

    @ApiModelProperty(required = true, value = "设备类型id", example = "999")
    private Integer deviceTypeId;

    @ApiModelProperty(required = true, value = "设备类型名称", example = "烧烤机")
    private String deviceTypeName;

    /**
     * 设备批号
     */
    @ApiModelProperty(required = true, value = "设备批号", example = "F20200202")
    private String lotCode;

    /**
     * 是否可用
     */
    @ApiModelProperty(required = true, value = "是否可用", example = "true")
    private Boolean canUse;

    @ApiModelProperty(required = true, value = "用户id", example = "99")
    private Long userId;

    @ApiModelProperty(required = true, value = "用户绑定手机号", example = "18976960000")
    private String mobile;

    @ApiModelProperty(required = true, value = "设备激活时间", example = "2020-03-11 22:53:23")
    private LocalDateTime activeTime;

}
