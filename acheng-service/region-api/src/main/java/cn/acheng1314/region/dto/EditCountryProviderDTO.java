package cn.acheng1314.region.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * @author fangjiawen
 * @date 2020/4/13 11:56
 * @Description: 修改国家服务商
 */
@Data
public class EditCountryProviderDTO {

    @ApiModelProperty(required = true, value = "主键id", example = "1")
    @NotNull(message = "唯一标识不能为空")
    private Long id;

    @ApiModelProperty(required = true, value = "服务商id", example = "1")
    @NotNull(message = "服务商信息不存在！请检查！")
    private Integer providerId;

    @ApiModelProperty(required = true, value = "国家id", example = "1")
    @NotNull(message = "国家代码信息不存在！请检查！")
    private Long countryId;


}
