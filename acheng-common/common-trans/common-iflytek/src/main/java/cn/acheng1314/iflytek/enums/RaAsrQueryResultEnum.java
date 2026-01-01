package cn.acheng1314.iflytek.enums;

import acheng1314.cn.exceptions.BusinessException;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.stream.Stream;

/**
 * @Title: 异步转写查询状态返回结果
 * @Author: X-TAN
 * @Date: 2020/6/5 11:57
 */
@Getter
@AllArgsConstructor
public enum RaAsrQueryResultEnum {

    STARTED(0, "任务创建完成"),

    UPLOAD_FINISH(1, "上传完成"),

    MERGED(2, "音频合并完成"),

    TRANSCRIBING(3, "音频转写中"),

    TRANSFER_RESULT_PROCESSING(4, "转写结果处理中"),

    TRANSCRIBE_FINISH(5, "转写完成"),

    TRANSCRIBE_RESULT_UPLOAD_FINISH(9, "转写结果上传完成");

    private final Integer status;

    private final String desc;

    public static RaAsrQueryResultEnum getEnum(Integer status) {
        return Stream.of(RaAsrQueryResultEnum.values())
                .filter(item -> item.getStatus().equals(status))
                .findFirst()
                .orElse(null);
    }
}
