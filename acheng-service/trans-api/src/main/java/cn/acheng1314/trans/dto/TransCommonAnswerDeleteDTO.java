package cn.acheng1314.trans.dto;

import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
public class TransCommonAnswerDeleteDTO {

    @NotNull(message = "删除ID不能为空")
    private Integer id;
}
