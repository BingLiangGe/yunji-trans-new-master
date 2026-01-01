package cn.acheng1314.aliyun.model;

import cn.acheng1314.aliyun.enums.AliYunAsyncTransferStatusEnum;
import lombok.Getter;
import lombok.Setter;

/**
 * @Title: 创建异步转写任务返回对象
 * @Author: X-TAN
 * @Date: 2020/6/11 11:28
 */
@Getter
@Setter
public class AliAsyncTransferResponse {
    /**
     * 请求id
     */
    private String requestId;

    /**
     * 状态
     */
    private AliYunAsyncTransferStatusEnum statusEnum;

    /**
     * 任务id
     */
    private String taskId;

    /**
     * 识别音频的总时长（毫秒）
     */
    private Long bizDuration;

    /**
     * 时间戳（单位为毫秒），表示录音文件识别完成的时间。
     */
    private Long solveTime;

    /**
     * 识别结果
     */
    private String result;
}
