package cn.acheng1314.trans.ats.iflytek;

import lombok.Data;

/**
 * 科大讯飞结果集实体
 *
 * @author: X-TAN
 * @date: 2021-04-29 16:41
 */
@Data
public class IflytekAsrResult {

    /**
     * 唯一标识
     */
    private String tag;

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
