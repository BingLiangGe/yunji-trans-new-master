package cn.acheng1314.region.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;
import java.io.Serializable;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel("获取渠道信息包装")
public class GetRegionDTO implements Serializable {

    @ApiModelProperty(required = true, value = "渠道ID", example = "1")
    @NotNull(message = "渠道信息不存在！请检查！")
    private Integer regionId;
}

