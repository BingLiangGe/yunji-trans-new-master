package cn.acheng1314.trans.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 微软翻译语言
 */
@Data
@ApiModel("微软翻译语言")
public class UpdateTransLangMicrosoftDTO implements Serializable {


    @ApiModelProperty(required = true, value = "语言id", example = "1")
    @NotNull(message = "修改id不能为空")
    private Long id;
    @ApiModelProperty(required = true, value = "语言中文名", example = "德语")
    @NotNull(message = "中文名称不能为空")
    private String langNameZh;

    @ApiModelProperty(required = true, value = "语言英文名称", example = "de")
    private String langNameEn;

    @ApiModelProperty(required = true, value = "语言id", example = "122")
    @NotNull(message = "语言id不能为空")
    private Long langId;

    @ApiModelProperty(required = true, value = "文本翻译语言code", example = "zh-CN")
    @NotNull(message = "文本翻译code不能为空")
    private String tt;

    @ApiModelProperty(required = true, value = "ASR识别code", example = "zh")
    @NotNull(message = "asr code不能为空")
    private String st;
    @ApiModelProperty(required = true, value = "tts code", example = "zh")
    @NotNull(message = "tts code不能为空")
    private String tts;

    @ApiModelProperty(required = true, value = "声音通道", example = "1")
    @NotNull(message = "声音通道不能为空")
    private String voiceName;

    @ApiModelProperty(required = true, value = "声音性别", example = "1")
    private Integer gender;
    @ApiModelProperty(required = false, value = "创建时间", example = "2020-03-11 22:53:23")
    private LocalDateTime createTime;

    @ApiModelProperty(required = false, value = "更新时间", example = "2020-03-11 22:53:23")
    private LocalDateTime updateTime;


}