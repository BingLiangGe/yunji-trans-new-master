package cn.acheng1314.niu.model;

import lombok.Builder;
import lombok.Getter;

/**
 * @Title:
 * @Author: X-TAN
 * @Date: 2020/6/12 18:41
 */
@Getter
@Builder
public class WordsResponse {

    /**
     * 账号
     */
    private final String account;

    /**
     * 返回状态，status = true标识添加成功
     */
    private final Boolean status;

    /**
     * 返回消息，status = false 返回的异常信息
     */
    private final String msg;

    /**
     * 术语在翻译通道的唯一标记
     */
    private final String id;
}
