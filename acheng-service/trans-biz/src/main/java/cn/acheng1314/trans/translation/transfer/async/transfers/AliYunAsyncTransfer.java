package cn.acheng1314.trans.translation.transfer.async.transfers;

import cn.acheng1314.aliyun.AliYunServer;
import cn.acheng1314.aliyun.enums.AliYunAsyncTransferStatusEnum;
import cn.acheng1314.aliyun.model.AliAsyncTransferResponse;
import cn.acheng1314.trans.translation.common.annotation.Property;
import cn.acheng1314.trans.enums.AsyncTransferStatusEnum;
import cn.acheng1314.trans.translation.common.model.ChannelRequestParamsModel;
import cn.acheng1314.trans.translation.common.model.async.AsyncTransferChannelRequestModel;
import cn.acheng1314.trans.translation.common.model.async.CreateAsyncTaskResponseModel;
import cn.acheng1314.trans.translation.common.model.async.QueryAsyncTaskResponseModel;
import cn.acheng1314.trans.translation.common.model.params.AliYunParams;
import cn.acheng1314.trans.translation.transfer.async.AsyncTransferService;
import org.springframework.stereotype.Component;

/**
 * @Title: 阿里云异步转写服务
 * @Author: X-TAN
 * @Date: 2020/6/11 13:49
 */
@Component
public class AliYunAsyncTransfer implements AsyncTransferService {

    @Property
    @Override
    public CreateAsyncTaskResponseModel createTask(AsyncTransferChannelRequestModel request, ChannelRequestParamsModel params) {
        AliYunParams aliYunParams = (AliYunParams) params.getParams();
        AliAsyncTransferResponse response = AliYunServer.asyncTransferCreateTask(
                aliYunParams.getHost()
                , aliYunParams.getAccessKeyId()
                , aliYunParams.getSecretAccessKey()
                , request.getSourcesLanguageCode()
                , request.getFileUrl()
        );
        if (null == response.getStatusEnum()) {
            return CreateAsyncTaskResponseModel.failed("访问无响应");
        }
        if (!AliYunAsyncTransferStatusEnum.SUCCESS.equals(response.getStatusEnum())) {
            return CreateAsyncTaskResponseModel.failed(response.getStatusEnum().getDesc());
        }
        return CreateAsyncTaskResponseModel.success(response.getTaskId());
    }

    @Property
    @Override
    public QueryAsyncTaskResponseModel queryStatusAndGetResult(AsyncTransferChannelRequestModel request, ChannelRequestParamsModel params) {
        AliYunParams aliYunParams = (AliYunParams) params.getParams();
        AliAsyncTransferResponse response = AliYunServer.asyncTransferQueryTask(
                aliYunParams.getHost()
                , aliYunParams.getAccessKeyId()
                , aliYunParams.getSecretAccessKey()
                , request.getRequestId()
        );
        return AliYunAsyncTransferStatusEnum.SUCCESS.equals(response.getStatusEnum())
                ? QueryAsyncTaskResponseModel.success(convertStatusEnum(response.getStatusEnum()), response.getResult())
                : QueryAsyncTaskResponseModel.success(convertStatusEnum(response.getStatusEnum()));
    }

    /**
     * 转换状态
     *
     * @return
     */
    private AsyncTransferStatusEnum convertStatusEnum(AliYunAsyncTransferStatusEnum statusEnum) {
        if (AliYunAsyncTransferStatusEnum.SUCCESS.equals(statusEnum)) {
            return AsyncTransferStatusEnum.FINISH;
        } else if (AliYunAsyncTransferStatusEnum.QUEUEING.equals(statusEnum)) {
            return AsyncTransferStatusEnum.UPLOADING;
        } else if (AliYunAsyncTransferStatusEnum.RUNNING.equals(statusEnum)) {
            return AsyncTransferStatusEnum.TRANSCRIBING;
        } else {
            return AsyncTransferStatusEnum.FAILED;
        }
    }
}
