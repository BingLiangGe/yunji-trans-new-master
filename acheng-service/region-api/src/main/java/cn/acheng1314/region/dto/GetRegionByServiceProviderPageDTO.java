package cn.acheng1314.region.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.List;

@Data
@ApiModel("根据服务商查询渠道信息包装")
@AllArgsConstructor
public class GetRegionByServiceProviderPageDTO implements Serializable {


    @ApiModelProperty(required = true, value = "每页条数", example = "15")
    @NotNull(message = "列表查询必须有每页条数！")
    private Long pageSize;

    @ApiModelProperty(required = true, value = "页码", example = "1")
    @NotNull(message = "列表查询必须有页码！")
    private Long pageNum;

    @ApiModelProperty(required = true, value = "服务商ID列表", example = "[1,2,3,4]")
    @NotNull(message = "服务商信息不存在！请检查！")
    private List<Integer> serviceProviderIds;

    public GetRegionByServiceProviderPageDTO() {
    }
}
