package cn.acheng1314.region.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * 服务商返回信息包装实体
 *
 * @author cheng
 */
@Data
@ApiModel("服务商返回信息包装")
public class ServiceProviderVO implements Serializable {

    @ApiModelProperty(required = true, value = "渠道id", example = "86")
    private Integer regionId;

    /**
     * 服务商名称
     */
    @ApiModelProperty(required = true, value = "服务商名称", example = "服务商001")
    private String name;

    /**
     * 服务商描述
     */
    @ApiModelProperty(required = true, value = "服务商描述", example = "服务商001的描述说明")
    private String remark;

    /**
     * 服务商地址
     */
    @ApiModelProperty(required = true, value = "服务商接口地址", example = "服务商接口")
    private String url;

    /**
     * ws链接地址
     */
    @ApiModelProperty(required = true, value = "服务商ws接口地址", example = "服务商ws接口")
    private String ws;

    /**
     * 服务商oss地址
     */
    @ApiModelProperty(required = true, value = "服务商oss接口地址", example = "服务商oss接口")
    private String oss;

}
