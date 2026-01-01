package cn.acheng1314.trans.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Data
public class TransCommonAnswerUpdateDTO {

    //id
    @NotNull(message = "id不能为空")
    private Integer id;

    //回答
    @NotBlank(message = "回答内容不能为空")
    private String answer;
}
