package cn.acheng1314.trans.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.Set;

/**
 * @Title: TT翻译词典添加实体
 * @Author: X-TAN
 * @Date: 2020/6/12 20:14
 */
@Data
public class TransTtWordsPutDTO implements Serializable {

    /**
     * 词典id
     */
    private Integer id;

    /**
     * 源文本
     */
    @NotBlank(message = "源语言文本不能为空")
    private String fromText;

    /**
     * 目标文本
     */
    @NotBlank(message = "目标语言文本不能为空")
    private String toText;

    /**
     * 源语言id
     */
    @NotNull(message = "源语言id不能为空")
    private Integer fromId;

    /**
     * 目标语言id
     */
    @NotNull(message = "目标语言id不能为空")
    private Integer toId;

    /**
     * 选择的翻译通道id列表
     */
    @NotEmpty(message = "翻译通道id列表不能为空")
    private Set<Integer> channelIds;
}
