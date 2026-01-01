package cn.acheng1314.trans.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Data
public class TransCommonAnswerListDTO {

    private String question;

    private Integer regionId;

}
