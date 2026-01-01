package cn.acheng1314.trans.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serializable;

@Data
@ApiModel("源语言目标语言区域默认平台")
public class GetTransLangDefaultDTO implements Serializable {

    @ApiModelProperty(required = true, value = "源语言id", example = "122")
    @NotNull(message = "源语言不能为空")
    private Long fromLangId;
    @ApiModelProperty(required = true, value = "目标语言id", example = "26")
    @NotNull(message = "目标语言不能为空")
    private Long toLangId;
    @ApiModelProperty(required = true, value = "区域", example = "cn")
    @NotNull(message = "区域不能为空")
    private String regionCode;
}
