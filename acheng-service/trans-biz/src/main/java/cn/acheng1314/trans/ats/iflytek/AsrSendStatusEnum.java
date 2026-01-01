package cn.acheng1314.trans.ats.iflytek;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 传输枚举
 *
 * @author: X-TAN
 * @date: 2021-04-29 16:39
 */
@Getter
@AllArgsConstructor
public enum AsrSendStatusEnum {
    /**
     * 开始
     */
    FIRST(0),

    /**
     * 发送中
     */
    MID(1),

    /**
     * 结束
     */
    END(2);

    private final Integer code;
}
