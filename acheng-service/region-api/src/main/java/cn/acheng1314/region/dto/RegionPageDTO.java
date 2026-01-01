package cn.acheng1314.region.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serializable;

@Data
@ApiModel("渠道列表查询包装信息")
public class RegionPageDTO implements Serializable {


    @ApiModelProperty(required = true, value = "每页条数", example = "15")
    @NotNull(message = "列表查询必须有每页条数！")
    private Long pageSize;

    @ApiModelProperty(required = true, value = "页码", example = "1")
    @NotNull(message = "列表查询必须有页码！")
    private Long pageNum;

    @ApiModelProperty(required = false, value = "渠道名称", example = "第一渠道")
    private String name;


    @ApiModelProperty(required = false, value = "服务商ID", example = "1")
    private Integer serviceProviderId;


    @ApiModelProperty(required = false, value = "是否是企业，不传为全部", example = "1")
    private Boolean isCompany;

}
