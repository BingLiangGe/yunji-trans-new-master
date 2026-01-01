package cn.acheng1314.trans.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.List;

/**
 * 删除TTS日志
 */
@Data
@ApiModel("删除TTS日志")
public class DelTTSLogDTO implements Serializable {

    @ApiModelProperty(required = true, value = "语种集合", example = "[abc]")
    @NotNull(message = "删除的id不能为空，必须存在")
    private List<String> ids;
}
