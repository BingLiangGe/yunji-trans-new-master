package cn.acheng1314.trans.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * @Title:
 * @Author: X-TAN
 * @Date: 2020/6/13 14:24
 */
@Data
public class TransTtWordsSupportChannelsDTO implements Serializable {

    /**
     * 源文本
     */
    @NotBlank(message = "fromText不能为空")
    private String fromText;

    /**
     * 目标文本
     */
    @NotBlank(message = "toText不能为空")
    private String toText;

    /**
     * 源语言id
     */
    @NotNull(message = "fromId不能为空")
    private Integer fromId;

    /**
     * 当mode为TT时才有目标语言
     * 目标语言id
     */
    @NotNull(message = "toId不能为空")
    private Integer toId;

    /**
     * 类型，新增还是修改
     */
    @NotBlank(message = "type必须为，ADD|EDIT其中一种")
    private String type;

}
