package cn.acheng1314.trans.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serializable;


/**
 * 文本翻译日志
 */

@Data
@ApiModel("翻译日志ID查询")
public class TransTTLogGetDTO implements Serializable {

    @ApiModelProperty(required = true, value = "创建为uuid", example = "abcdasadfasdf")
    @NotNull(message = "id不能为空，必须唯一")
    private String id;


}
