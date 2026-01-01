package cn.acheng1314.trans.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@ApiModel("tts asr默认渠道")
public class TransTtsDefaultDTO implements Serializable {

    @ApiModelProperty(required = true, value = "语种id", example = "122")
    @NotNull(message = "语种id不能为空")
    private Integer id;

    @ApiModelProperty(required = true, value = "语言中文名称", example = "中文简体")
    @NotNull(message = "中文名称不能为空")
    private String langNameZh;

    @ApiModelProperty(required = true, value = "英文名称", example = "chinese")
    private String langNameEn;

    @ApiModelProperty(required = false, value = "文本翻译默认渠道", example = "1")
    private Integer ttTflag;

    @ApiModelProperty(required = true, value = "tts默认渠道", example = "4")
    private Integer ttsTflag;

    @ApiModelProperty(required = true, value = "asr默认渠道", example = "4")
    private Integer asrTflag;
}