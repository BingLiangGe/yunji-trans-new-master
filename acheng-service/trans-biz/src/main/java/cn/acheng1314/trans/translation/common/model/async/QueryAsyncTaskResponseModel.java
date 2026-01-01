package cn.acheng1314.trans.translation.common.model.async;

import cn.acheng1314.trans.enums.AsyncTransferStatusEnum;
import lombok.Builder;
import lombok.Getter;

/**
 * @Title:
 * @Author: X-TAN
 * @Date: 2020/6/5 19:52
 */

@Builder(toBuilder = true)
@Getter
public class QueryAsyncTaskResponseModel {

    /**
     * 是否成功
     */
    private final Boolean success;

    /**
     * 转写状态
     */
    private final AsyncTransferStatusEnum status;

    /**
     * 返回的消息
     */
    private final String msg;

    /**
     * 当转写状态为成功完成的时候
     */
    private final String contentText;

    public static QueryAsyncTaskResponseModel failed(String msg) {
        return QueryAsyncTaskResponseModel.builder()
                .success(Boolean.FALSE)
                .status(AsyncTransferStatusEnum.FAILED)
                .msg(msg)
                .build();
    }

    public static QueryAsyncTaskResponseModel success(AsyncTransferStatusEnum status, String contentText) {
        return QueryAsyncTaskResponseModel.builder()
                .success(Boolean.TRUE)
                .status(status)
                .contentText(contentText)
                .build();
    }

    public static QueryAsyncTaskResponseModel success(AsyncTransferStatusEnum status) {
        return success(status, null);
    }

}
