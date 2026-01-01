package cn.acheng1314.region.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * @author fangjiawen
 * @date 2020/4/13 10:05
 * @Description:
 */
@Data
@ApiModel("获取渠道信息包装")
@AllArgsConstructor
public class GetProviderDTO {

    @ApiModelProperty(required = true, value = "渠道ID", example = "1")
    @NotNull(message = "渠道信息不存在！请检查！")
    private Integer regionId;

    @ApiModelProperty(required = false, value = "国家简称", example = "1")
    private String countryCode;

    public GetProviderDTO() {
    }
}
