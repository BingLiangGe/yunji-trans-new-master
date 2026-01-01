package cn.acheng1314.iflytek.responce;

import lombok.Data;

/**
 * @Title:
 * @Author: X-TAN
 * @Date: 2020/6/5 13:43
 */
@Data
public class RaAsrGetResultResponse {

    /**
     * 句子相对于本音频的起始时间，单位为ms
     */
    private Long bg;

    /**
     * 句子相对于本音频的终止时间，单位为ms
     */
    private Long ed;

    /**
     * 句子内容
     */
    private String onebest;

    /**
     * 说话人编号，从1开始，未开启说话人分离时speaker都为0
     */
    private Integer speaker;
}
