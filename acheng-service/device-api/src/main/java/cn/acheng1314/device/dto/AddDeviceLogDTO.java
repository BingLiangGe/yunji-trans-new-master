package cn.acheng1314.device.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * @Author: JiaWen_Fang
 * @Description: 添加设备日志
 * @Date: 2020/4/17 10:52
 * @Modified By:
 */
@Data
public class AddDeviceLogDTO {

    @ApiModelProperty(required = true, value = "设备唯一识别标志", example = "A001")
    @NotNull(message = "设备信息不存在，请检查！")
    private String deviceTag;

    @ApiModelProperty(required = false, value = "设备名称", example = "")
    private String name;

    @ApiModelProperty(required = false, value = "url", example = "www.baidu.com")
    private String url;

    @ApiModelProperty(required = false, value = "是否锁定", example = "true")
    private Boolean isLock;


}
