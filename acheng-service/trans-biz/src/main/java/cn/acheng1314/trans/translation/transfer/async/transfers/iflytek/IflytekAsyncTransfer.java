package cn.acheng1314.trans.translation.transfer.async.transfers.iflytek;

import cn.acheng1314.iflytek.IflytekServer;
import cn.acheng1314.iflytek.enums.RaAsrQueryResultEnum;
import cn.acheng1314.iflytek.responce.ApiResponse;
import cn.acheng1314.iflytek.reuqest.PrepareRequest;
import cn.acheng1314.trans.translation.transfer.async.AsyncTransferService;
import cn.acheng1314.trans.translation.common.annotation.Property;
import cn.acheng1314.trans.enums.AsyncTransferStatusEnum;
import cn.acheng1314.trans.translation.common.model.async.AsyncTransferChannelRequestModel;
import cn.acheng1314.trans.translation.common.model.async.CreateAsyncTaskResponseModel;
import cn.acheng1314.trans.translation.common.model.async.QueryAsyncTaskResponseModel;
import cn.acheng1314.trans.translation.common.model.ChannelRequestParamsModel;
import cn.acheng1314.trans.translation.common.model.params.IflytekParams;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @Title: 科大讯飞异步转写服务实现类
 * @Author: X-TAN
 * @Date: 2020/6/5 20:32
 */
@Component
public class IflytekAsyncTransfer implements AsyncTransferService {

    @Autowired
    private IflytekAsyncTransferAsync iflytekAsyncTransferAsync;

    @Property
    @Override
    public CreateAsyncTaskResponseModel createTask(AsyncTransferChannelRequestModel request, ChannelRequestParamsModel params) {
        byte[] data = request.getData();

        // 记录数据长度（字节）
        double length = Double.parseDouble(data.length + "");

        //科大讯飞希望切片音频，每一片不超过的大小（10m）
        int size = 1024 * 1024 * 10;

        //计算向上取整 11m 就是2片
        double sliceNum = Math.ceil(length / size);

        //构建创建转写任务请求参数
        IflytekParams iParams = (IflytekParams) params.getParams();
        PrepareRequest prepareRequest = PrepareRequest.builder()
                .fileName(request.getFileName())
                .languageCode(request.getSourcesLanguageCode())
                .fileLength(data.length)
                .sliceNum((int) sliceNum)
                .build();

        //创建转写任务
        ApiResponse prepare = IflytekServer.prepare(iParams.getHost(), iParams.getAppId(), iParams.getSecretKey(), prepareRequest);

        //如果创建不成功，则直接返回
        if (null == prepare) return CreateAsyncTaskResponseModel.failed("访问接口超时");
        if (StringUtils.isBlank(prepare.getData())) return CreateAsyncTaskResponseModel.failed(prepare.getFailed());

        String taskId = prepare.getData();

        //执行异步线程上传文件并且合并文件
        iflytekAsyncTransferAsync.uploadAndMerge(request.getFileName(), taskId, size, data, iParams);
        return CreateAsyncTaskResponseModel.success(taskId);
    }

    @Property
    @Override
    public QueryAsyncTaskResponseModel queryStatusAndGetResult(AsyncTransferChannelRequestModel request, ChannelRequestParamsModel params) {
        IflytekParams iParams = (IflytekParams) params.getParams();
        ApiResponse apiResponse = IflytekServer.getProgress(iParams.getHost(), iParams.getAppId(), iParams.getSecretKey(), request.getRequestId());

        if (null == apiResponse) return QueryAsyncTaskResponseModel.failed("访问通道超时");

        /**
         * 不成功返回的错误信息
         */
        if (apiResponse.getOk() != 0) return QueryAsyncTaskResponseModel.failed(apiResponse.getFailed());
        JSONObject jsonObject = JSON.parseObject(apiResponse.getData());
        RaAsrQueryResultEnum statusEnum = RaAsrQueryResultEnum.getEnum(jsonObject.getInteger("status"));

        /**
         * 如果已经转写完成了返回文本内容
         */
        if (RaAsrQueryResultEnum.TRANSCRIBE_RESULT_UPLOAD_FINISH.equals(statusEnum)) {
            //获取结果接口
            ApiResponse result = IflytekServer.getResult(iParams.getHost(), iParams.getAppId(), iParams.getSecretKey(), request.getRequestId());
            JSONArray jsonArray = JSON.parseArray(Objects.requireNonNull(result).getData());
            String contentText = jsonArray.stream()
                    .map(item -> ((JSONObject) item).getString("onebest"))
                    .collect(Collectors.joining("\n"));
            return QueryAsyncTaskResponseModel.success(statusConvert(statusEnum), contentText);
        }
        return QueryAsyncTaskResponseModel.success(statusConvert(statusEnum));
    }

    /**
     * 返回状态转换为系统状态
     *
     * @param raAsrQueryResultEnum 通道返回的状态
     * @return
     */
    private AsyncTransferStatusEnum statusConvert(RaAsrQueryResultEnum raAsrQueryResultEnum) {
        if (RaAsrQueryResultEnum.STARTED.equals(raAsrQueryResultEnum)) {
            return AsyncTransferStatusEnum.STARTED;
        } else if (RaAsrQueryResultEnum.UPLOAD_FINISH.equals(raAsrQueryResultEnum)
                || RaAsrQueryResultEnum.MERGED.equals(raAsrQueryResultEnum)) {
            return AsyncTransferStatusEnum.UPLOADING;
        } else if (RaAsrQueryResultEnum.TRANSFER_RESULT_PROCESSING.equals(raAsrQueryResultEnum)
                || RaAsrQueryResultEnum.TRANSCRIBE_FINISH.equals(raAsrQueryResultEnum)
                || RaAsrQueryResultEnum.TRANSCRIBING.equals(raAsrQueryResultEnum)) {
            return AsyncTransferStatusEnum.TRANSCRIBING;
        } else {
            return AsyncTransferStatusEnum.FINISH;
        }
    }
}
