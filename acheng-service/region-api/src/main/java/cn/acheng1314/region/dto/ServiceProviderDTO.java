package cn.acheng1314.region.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * @author yunji01
 */
@Data
@ApiModel(value = "创建、修改服务商对象")
public class ServiceProviderDTO implements Serializable {

    @ApiModelProperty(required = true, value = "服务商ID，修改才存在！", example = "999")
    private Integer id;

    @ApiModelProperty(required = true, value = "服务商简称", example = "JD")
    @NotEmpty(message = "服务商简称不能为空！")
    private String name;

    @ApiModelProperty(required = false, value = "服务商详细描述", example = "服务商001是中国境内最大的服务商之一")
    private String remark;

    @ApiModelProperty(required = true, value = "服务商url", example = "http://192.168.0.200:4999")
    @NotNull(message = "url不能为空！")
    private String url;

    @ApiModelProperty(required = true, value = "服务商ws", example = "ws://192.168.0.200:4999")
    @NotNull(message = "ws不能为空！")
    private String ws;

    @ApiModelProperty(required = true, value = "服务商oss", example = "http://oss.aliyun")
    @NotNull(message = "oss不能为空！")
    private String oss;
}
