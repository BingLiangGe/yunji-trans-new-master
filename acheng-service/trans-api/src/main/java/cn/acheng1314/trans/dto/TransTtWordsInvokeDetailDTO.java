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
public class TransTtWordsInvokeDetailDTO implements Serializable {

    @NotNull(message = "术语id不能为空")
    private Integer id;

}
