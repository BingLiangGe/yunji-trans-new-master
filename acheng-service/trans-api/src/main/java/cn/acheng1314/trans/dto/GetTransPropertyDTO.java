package cn.acheng1314.trans.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serializable;

@Data
@ApiModel("获取渠道信息包装")
@AllArgsConstructor
public class GetTransPropertyDTO implements Serializable {

    @ApiModelProperty(required = true, value = "服务商ID", example = "1")
    @NotNull(message = "服务商信息不存在！请检查！")
    private Integer id;

    public GetTransPropertyDTO() {
    }
}