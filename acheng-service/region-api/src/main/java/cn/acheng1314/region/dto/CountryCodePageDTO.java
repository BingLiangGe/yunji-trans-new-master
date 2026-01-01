package cn.acheng1314.region.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * @author fangjiawen
 * @date 2020/4/13 10:40
 * @Description:
 */
@Data
@ApiModel("国家配置列表查询包装信息")
public class CountryCodePageDTO {

    @ApiModelProperty(required = true, value = "每页条数", example = "15")
    @NotNull(message = "列表查询必须有每页条数！")
    private Long pageSize;

    @ApiModelProperty(required = true, value = "页码", example = "1")
    @NotNull(message = "列表查询必须有页码！")
    private Long pageNum;

    @ApiModelProperty(required = false, value = "中文名称", example = "中国")
    private String chineseName;

}
