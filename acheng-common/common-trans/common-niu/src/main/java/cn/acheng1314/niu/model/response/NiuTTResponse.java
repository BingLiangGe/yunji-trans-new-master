package cn.acheng1314.niu.model.response;

import lombok.Builder;
import lombok.Getter;

/**
 * @Title:
 * @Author: X-TAN
 * @Date: 2020/6/15 16:39
 */
@Getter
@Builder
public class NiuTTResponse {
    /**
     * 请求唯一标识
     */
    private final String requestId;

    /**
     * 错误码 返回0代表成功
     */
    private final String errorCode;

    /**
     * 错误信息
     */
    private final String errorMsg;

    /**
     * 翻译结果
     */
    private final String resultText;
}
