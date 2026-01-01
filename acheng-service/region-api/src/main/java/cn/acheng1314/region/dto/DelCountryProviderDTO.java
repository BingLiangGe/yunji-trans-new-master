package cn.acheng1314.region.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * @author fangjiawen
 * @date 2020/4/13 13:58
 * @Description:
 */
@Data
@ApiModel("删除国家服务商配置包装")
public class DelCountryProviderDTO {

    @ApiModelProperty(required = true, value = "配置ID列表", example = "[1,2,3,4]")
    @NotNull(message = "信息不存在！请检查！")
    private List<Long> countryProviderIds;

}
