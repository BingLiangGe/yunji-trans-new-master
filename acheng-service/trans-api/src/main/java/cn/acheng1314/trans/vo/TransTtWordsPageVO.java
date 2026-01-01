package cn.acheng1314.trans.vo;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * @Title: TT翻译词典查询传输对象实体
 * @Author: X-TAN
 * @Date: 2020/6/12 20:14
 */
@Data
public class TransTtWordsPageVO implements Serializable {
    /**
     * 术语id
     */
    private Integer id;
    /**
     * 源语言id
     */
    private Integer fromId;

    /**
     * 目标语言id
     */
    private Integer toId;

    /**
     * 源语言描述
     */
    private String fromLangName;

    /**
     * 目标语言描述
     */
    private String toLangName;

    /**
     * 源文本
     */
    private String fromText;

    /**
     * 目标文本
     */
    private String toText;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;
}
