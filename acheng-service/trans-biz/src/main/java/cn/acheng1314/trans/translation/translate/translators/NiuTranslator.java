package cn.acheng1314.trans.translation.translate.translators;

import cn.acheng1314.niu.NiuServer;
import cn.acheng1314.niu.model.NiuTTRequest;
import cn.acheng1314.niu.model.response.NiuTTResponse;
import cn.acheng1314.trans.translation.translate.TranslatorService;
import cn.acheng1314.trans.translation.common.annotation.Property;
import cn.acheng1314.trans.translation.common.model.ChannelRequestParamsModel;
import cn.acheng1314.trans.translation.common.model.ChannelResponseModel;
import cn.acheng1314.trans.translation.common.model.basics.TranslateChannelRequestModel;
import cn.acheng1314.trans.translation.common.model.params.NiuParams;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

/**
 * @Title: 小牛翻译者服务
 * @Author: X-TAN
 * @Date: 2020/4/8 14:15
 */
@Slf4j
@Component
public class NiuTranslator implements TranslatorService {

    @Property
    @Override
    public ChannelResponseModel textToText(TranslateChannelRequestModel request, ChannelRequestParamsModel params) {
        NiuParams niuParams = (NiuParams) params.getParams();
        log.info("NIU -> [TT] -> host：{}, apiKey：{}",niuParams.getHost(),niuParams.getApiKey());
        //转换参数
        NiuTTRequest niuTTRequest = NiuTTRequest.builder()
                .apiKey(niuParams.getApiKey())
                .host(niuParams.getHost())
                .sourcesLanguageCode(request.getSourcesLanguageCode())
                .targetLanguageCode(request.getTargetLanguageCode())
                .text(request.getData().toString())
                .build();
        String result = NiuServer.textToText(niuTTRequest);
        //解析返回结果
        //{"from":"zh","tgt_text":"I'm Chinese","to":"en"} SUCCESS
        //{"apikey":"","error_code":"13002","error_msg":"apikey is empty","from":"zh","src_text":"我是中国人","to":"en"} ERROR
        JSONObject resultJson = JSON.parseObject(result);
        String code = resultJson.getString("error_code");
        return StringUtils.isNotBlank(code)
                ? ChannelResponseModel.fail(request, params, code, resultJson.getString("error_msg"))
                : ChannelResponseModel.success(request, params, resultJson.getString("tgt_text"));
    }

//    @Property
//    @Override
//    public ChannelResponseModel textToText(TranslateChannelRequestModel request, ChannelRequestParamsModel params) {
//        NiuParams niuParams = (NiuParams) params.getParams();
//
//        //转换参数
//        NiuTTRequest niuTTRequest = NiuTTRequest.builder()
//                .apiKey(niuParams.getApiKey())
//                .host(niuParams.getHost())
//                .sourcesLanguageCode(request.getSourcesLanguageCode())
//                .targetLanguageCode(request.getTargetLanguageCode())
//                .text(request.getData().toString())
//                .requestId(request.getRequestId())
//                .build();
//        NiuTTResponse response = NiuServer.textToTextByWs(niuTTRequest);
//        return StringUtils.isNotBlank(response.getErrorCode())
//                ? ChannelResponseModel.fail(request, params, response.getErrorCode(), response.getErrorMsg())
//                : ChannelResponseModel.success(request, params, response.getResultText());
//    }


    @Override
    public ChannelResponseModel voiceToText(TranslateChannelRequestModel request, ChannelRequestParamsModel params) {
        return null;
    }

    @Override
    public ChannelResponseModel textToVoice(TranslateChannelRequestModel request, ChannelRequestParamsModel params) {
        return null;
    }
}
