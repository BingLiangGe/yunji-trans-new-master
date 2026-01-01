package cn.acheng1314.device.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serializable;

@Data
@ApiModel("设备日志查询包装")
public class PutDeviceLogDTO implements Serializable {

    @ApiModelProperty(required = true, value = "设备唯一标志", example = "A001")
    @NotNull(message = "设备信息不存在，请检查！")
    private String deviceTag;

    @ApiModelProperty(required = true, value = "日志文件名", example = "aaa.zip")
    @NotNull(message = "文件名称不能为空！")
    private String name;

    @ApiModelProperty(required = true, value = "日志文件oss地址", example = "http://www.baidu.com/aaa.zip")
    @NotNull(message = "文件地址不存在！")
    private String url;

}
