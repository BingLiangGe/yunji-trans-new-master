package cn.acheng1314.iflytek.model;

import lombok.Data;

import java.io.Serializable;

/**
 * 有道实时转写 结果
 */
@Data
public class IflytekStnResult implements Serializable {

    /**
     * 顺序
     */
    private Integer segId;

    /**
     * 返回的文本结果
     */
    private String text;

    /**
     * 是否是最终结果 true是，false 不是
     */
    private Boolean type;
}
