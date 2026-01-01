package cn.acheng1314.region.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.List;


@Data
@ApiModel("渠道列表查询包装")
@AllArgsConstructor
public class RegionListDTO implements Serializable {

    @ApiModelProperty(required = true, value = "渠道列表查询id", example = "[1,2,3,4]")
    @NotNull(message = "获取渠道列表id必须指定！")
    private List<Integer> ids;

    public RegionListDTO() {
    }
}
