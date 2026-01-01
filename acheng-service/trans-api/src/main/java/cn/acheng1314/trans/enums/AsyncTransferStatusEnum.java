package cn.acheng1314.trans.enums;

import acheng1314.cn.exceptions.BusinessException;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.stream.Stream;

/**
 * @Title: 异步转写状态枚举
 * @Author: X-TAN
 * @Date: 2020/6/5 16:55
 */

@Getter
@AllArgsConstructor
public enum AsyncTransferStatusEnum {
    /**
     * 转写失败
     */
    FAILED(-1, "转写失败"),

    /**
     * 任务创建完成
     */
    STARTED(1, "任务创建完成"),

    /**
     * 上传中
     */
    UPLOADING(2, "上传中"),

    /**
     * 转写中
     */
    TRANSCRIBING(3, "转写中"),

    /**
     * 转写完成
     */
    FINISH(4, "转写完成");

    /**
     * 状态值
     */
    private final Integer status;

    /**
     * 状态描述
     */
    private final String desc;

    public static AsyncTransferStatusEnum getEnum(Integer status) {
        return Stream.of(AsyncTransferStatusEnum.values()).filter(statusEnum -> statusEnum.getStatus().equals(status)).findFirst().orElseThrow(() -> new BusinessException("转写状态错误"));
    }

}
