package cn.acheng1314.trans.dto;

import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * @Title: TT翻译词典查询传输对象实体
 * @Author: X-TAN
 * @Date: 2020/6/12 20:14
 */
@Data
public class TransTtWordsPageDTO implements Serializable {

    @NotNull(message = "列表查询必须有每页条数！")
    private Integer pageSize;

    @NotNull(message = "列表查询必须有页码！")
    private Integer pageNum;

    /**
     * 源语言id
     */
    private Integer fromId;

    /**
     * 目标语言id
     */
    private Integer toId;
}
