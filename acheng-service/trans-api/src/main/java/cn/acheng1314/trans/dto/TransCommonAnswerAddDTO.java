package cn.acheng1314.trans.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Data
public class TransCommonAnswerAddDTO {

    @NotBlank(message = "所属问题不能为空")
    private String question;

    @NotBlank(message = "回答内容不能为空")
    private String answer;

    private Integer regionId;

    private String deviceTag;
}
