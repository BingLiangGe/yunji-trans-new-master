package cn.acheng1314.trans.translation.common.model.async;

import cn.acheng1314.trans.enums.TranslatorNameEnum;
import lombok.Builder;
import lombok.Getter;

/**
 * @Title: 创建异步转写任务返回对象
 * @Author: X-TAN
 * @Date: 2020/6/5 21:51
 */
@Getter
@Builder(toBuilder = true)
public class CreateAsyncTaskResponseModel {

    private final Boolean success;

    /**
     * 创建成功会返回的转写任务id
     */
    private final String taskId;

    /**
     * 返回的消息
     */
    private final String msg;

    /**
     * 返回该文件的oss地址
     */
    private final String url;

    /**
     * 服务提供者
     */
    private final TranslatorNameEnum translatorName;

    public static CreateAsyncTaskResponseModel success(String taskId) {
        return CreateAsyncTaskResponseModel.builder()
                .success(Boolean.TRUE)
                .taskId(taskId)
                .build();
    }

    public static CreateAsyncTaskResponseModel failed(String msg) {
        return CreateAsyncTaskResponseModel.builder()
                .success(Boolean.FALSE)
                .msg(msg)
                .build();
    }
}
