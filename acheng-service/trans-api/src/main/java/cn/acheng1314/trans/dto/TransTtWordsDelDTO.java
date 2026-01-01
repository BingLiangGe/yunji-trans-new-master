package cn.acheng1314.trans.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.Set;

/**
 * @Title: TT翻译词典删除实体
 * @Author: X-TAN
 * @Date: 2020/6/12 20:14
 */
@Data
public class TransTtWordsDelDTO implements Serializable {

    /**
     * 词典id
     */
    private Integer id;
}
