package cn.acheng1314.device.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serializable;

@Data
@ApiModel("app更新分页查询包装信息")
public class PageAppUpdateDTO implements Serializable {

    @ApiModelProperty(required = true, value = "每页条数", example = "15")
    @NotNull(message = "列表查询必须有每页条数！")
    private Long pageSize;

    @ApiModelProperty(required = true, value = "页码", example = "1")
    @NotNull(message = "列表查询必须有页码！")
    private Long pageNum;

    /**
     * app名称
     */
    private String appName;

    /**
     * app类型id
     */
    private Integer appTypeId;

    /**
     * 渠道id
     */
    private Integer regionId;

    /**
     * 是否灰度版本
     */
    private Boolean isBeta;

    /**
     * app版本
     */
    private Integer appVersion;

    /**
     * 设备类型
     */
    private Integer deviceType;

    /**
     * 是否为强制更新
     */
    private Boolean updateTag;

    /**
     * 是否为企业
     */
    @NotNull(message = "必须有企业版本过滤信息")
    private Boolean isCompany;
}
