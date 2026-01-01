package cn.acheng1314.trans.dto;

import cn.acheng1314.trans.tag.Add;
import cn.acheng1314.trans.tag.Query;
import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
public class TransCommonResultDTO {

    //文本id
    @NotNull(message = "原文本不能为空", groups = {Add.class, Query.class})
    private String transContent;

    //原语言ID
    @NotNull(message = "原语言id不能为空", groups = {Add.class})
    private Long fromId;

    //目标语言ID
    @NotNull(message = "目标语言id不能为空", groups = {Add.class})
    private Long toId;

    //翻译结果地址
    @NotNull(message = "翻译结果地址不能为空", groups = {Add.class})
    private String resultUrl;

    //翻译结果文本
    @NotNull(message = "翻译文本不能为空", groups = {Add.class})
    private String resultTxt;

}
