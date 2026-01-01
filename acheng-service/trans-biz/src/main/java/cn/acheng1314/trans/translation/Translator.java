package cn.acheng1314.trans.translation;

import cn.acheng1314.trans.translation.factory.AsyncTransferFactory;
import cn.acheng1314.trans.translation.factory.TranslatorFactory;
import cn.acheng1314.trans.enums.TranslationModeEnum;
import cn.acheng1314.trans.enums.TranslatorNameEnum;
import cn.acheng1314.trans.translation.common.model.ChannelRequestParamsModel;
import cn.acheng1314.trans.translation.common.model.async.AsyncTransferChannelRequestModel;
import cn.acheng1314.trans.translation.common.model.async.QueryAsyncTaskResponseModel;
import cn.acheng1314.trans.translation.common.model.ChannelResponseModel;
import cn.acheng1314.trans.translation.common.model.basics.TranslateRequestModel;
import cn.acheng1314.trans.translation.common.model.basics.TranslatorRequestToChannelRequestModelAdapter;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @Title: 基础翻译服务类
 * @Author: X-TAN
 * @Date: 2020/4/8 17:43
 */
@Slf4j
@Service
public class Translator {

    @Autowired
    private TranslatorFactory translatorFactory;

    @Autowired
    private AsyncTransferFactory asyncTransferFactory;

    @Autowired
    private TranslatorElection translatorElection;

    @Autowired
    private TranslatorRequestToChannelRequestModelAdapter adapter;

    /**
     * 基础翻译外放接口
     *
     * @param request 请求参数
     * @return
     */
    public ChannelResponseModel translate(TranslateRequestModel request) {

        log.info("翻译服务 -> 请求翻译服务类型：[{}], 是否预先选举：{}, 请求翻译数据：{}", request.getTranslationMode(), request.getTranslator(), request.logData());

        //如果未传入指定渠道，则自动选举
        if (null == request.getTranslator()) {
            TranslatorNameEnum translator = translatorElection.election(
                    request.getDeviceTag(), request.getTranslationMode(), request.getSourcesLanguageId(), request.getTargetLanguageId(), null);

            request = request.toBuilder().translator(translator).build();
        }
        //渠道翻译
        return translatorFactory.route(adapter.adapted(request));
    }

    /**
     * 查询异步转写状态，和获取异步转写结果
     *
     * @param taskId         任务id
     * @param translatorName 转写服务者
     * @return 返回转写状态，当返回的转写状态为 TRANSCRIBE_FINISH 的时候会将返回的转写结果写入contentText
     */
    public QueryAsyncTaskResponseModel asyncTaskStatusAndResult(String taskId, TranslatorNameEnum translatorName) {
        log.info("异步转写服务 -> 请求查询异步转写任务，翻译通道任务号为：{}, 翻译通道提供者为：{}", taskId, translatorName);
        AsyncTransferChannelRequestModel asyncTransferChannelRequestModel = new AsyncTransferChannelRequestModel();
        asyncTransferChannelRequestModel.setRequestId(taskId);
        asyncTransferChannelRequestModel.setTranslatorName(translatorName);
        asyncTransferChannelRequestModel.setTranslationMode(TranslationModeEnum.AASR);
        QueryAsyncTaskResponseModel response = asyncTransferFactory.getAsyncTransfer(translatorName).queryStatusAndGetResult(asyncTransferChannelRequestModel, ChannelRequestParamsModel.create());
        log.info("异步转写服务 -> 请求查询异步转写任务，翻译通道任务号为：{}, 翻译通道提供者为：{}，返回结果为：{}", taskId, translatorName, JSON.toJSONString(response));
        return response;
    }


}
