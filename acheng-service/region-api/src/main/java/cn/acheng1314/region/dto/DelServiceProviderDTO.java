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
@ApiModel("删除服务商信息包装")
@AllArgsConstructor
@NoArgsConstructor
public class DelServiceProviderDTO implements Serializable {

    @ApiModelProperty(required = true, value = "服务商ID列表", example = "[1,2,3,4]")
    @NotNull(message = "服务商信息不存在！请检查！")
    private List<Integer> serviceProviderIds;

}
