package cn.acheng1314.device.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.List;

@Data
@ApiModel("获取app升级信息")
public class GetAppUpdateDTO implements Serializable {

    @ApiModelProperty(required = true, value = "设备唯一标识符", example = "861622010000056")
    @NotNull(message = "设备唯一标志不能为空！")
    private String tag;

    @ApiModelProperty(required = true, value = "当前设备ip地址", example = "127.0.0.1")
    @NotNull(message = "设备当前IP地址不能为空！")
    private String ip;

    /*
     * 不传 package信息的时候，默认获取当前最新的正式版本
     */
    private List<AppVersionDTO> versions;
}
