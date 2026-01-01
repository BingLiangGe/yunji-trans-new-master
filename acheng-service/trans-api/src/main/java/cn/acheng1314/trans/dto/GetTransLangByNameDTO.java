package cn.acheng1314.trans.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serializable;

@Data
@ApiModel("名称查询")
public class GetTransLangByNameDTO implements Serializable {

    @ApiModelProperty(required = true, value = "名称查询", example = "中文简体")
    @NotNull(message = "名称不能为空")
    private String langNameZh;
}
