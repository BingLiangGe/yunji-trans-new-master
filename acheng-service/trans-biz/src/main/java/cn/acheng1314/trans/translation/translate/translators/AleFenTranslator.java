package cn.acheng1314.trans.translation.translate.translators;

import cn.acheng1314.alefen.AleFenServer;
import cn.acheng1314.alefen.model.AleFenASRRequest;
import cn.acheng1314.alefen.model.AleFenTTRequest;
import cn.acheng1314.alefen.model.AleFenTTSRequest;
import cn.acheng1314.trans.cache.token.AuthTokenCache;
import cn.acheng1314.trans.translation.translate.TranslatorService;
import cn.acheng1314.trans.translation.common.annotation.Property;
import cn.acheng1314.trans.translation.common.model.ChannelRequestParamsModel;
import cn.acheng1314.trans.translation.common.model.ChannelResponseModel;
import cn.acheng1314.trans.translation.common.model.basics.TranslateChannelRequestModel;
import cn.acheng1314.trans.translation.common.model.params.AleFenParams;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.stream.Collectors;

/**
 * @Title: AleFen翻译者服务
 * @Author: X-TAN
 * @Date: 2020/4/8 14:15
 */
@Slf4j
@Component
public class AleFenTranslator implements TranslatorService {

    @Autowired
    private AuthTokenCache authTokenCache;

    @Property
    @Override
    public ChannelResponseModel textToText(TranslateChannelRequestModel request, ChannelRequestParamsModel params) {
        AleFenParams aleFenParams = (AleFenParams) params.getParams();
        log.info("AleFen -> [TT] -> host：{}, username：{}",aleFenParams.getHost(),aleFenParams.getUserName());
        AleFenTTRequest aleFenTTRequest = AleFenTTRequest.builder()
                .accessToken(authTokenCache.getAuthToken(request.getTranslatorName(), aleFenParams, aleFenParams.getTokenKey()))
                .host(aleFenParams.getHost())
                .sourcesLanguageCode(request.getSourcesLanguageCode())
                .targetLanguageCode(request.getTargetLanguageCode())
                .text(request.getData().toString())
                .build();
        String result = AleFenServer.textToText(aleFenTTRequest);
        //如果返回为空，翻译失败
        if (StringUtils.isEmpty(result)) return ChannelResponseModel.fail(request, params);
        //不为空解析结果是否成功
        JSONObject resultObject = JSONObject.parseObject(result);
        //有返回错误信息，翻译失败，返回错误信息
        String message = resultObject.getString("message");
        if (StringUtils.isNotBlank(message)) return ChannelResponseModel.fail(request, params, null, message);
        //得到翻译内容
        JSONObject transObj = resultObject.getJSONObject("translation");
        String text = transObj.getString("text");
        return ChannelResponseModel.success(request, params, text);
    }

    @Property
    @Override
    public ChannelResponseModel voiceToText(TranslateChannelRequestModel request, ChannelRequestParamsModel params) {
        AleFenParams aleFenParams = (AleFenParams) params.getParams();
        AleFenASRRequest aleFenASRRequest = AleFenASRRequest.builder()
                .accessToken(authTokenCache.getAuthToken(request.getTranslatorName(), aleFenParams, aleFenParams.getTokenKey()))
                .host(aleFenParams.getHost())
                .languageCode(request.getSourcesLanguageCode())
                .build();
        String result = AleFenServer.voiceToText(aleFenASRRequest, (byte[]) request.getData());
        if (StringUtils.isBlank(result)) {
            return ChannelResponseModel.fail(request, params);
        }
        JSONObject aleFenAsrResult = JSONObject.parseObject(result);
        JSONArray jsonArray = aleFenAsrResult.getJSONObject("asr_result").getJSONArray("res");
        String text = jsonArray.stream().map(Object::toString).collect(Collectors.joining(""));
        if (StringUtils.isBlank(text)) {
            return ChannelResponseModel.fail(request, params);
        }
        return ChannelResponseModel.success(request, params, text);
    }

    @SneakyThrows
    @Property
    @Override
    public ChannelResponseModel textToVoice(TranslateChannelRequestModel request, ChannelRequestParamsModel params) {
        AleFenParams aleFenParams = (AleFenParams) params.getParams();
        AleFenTTSRequest aleFenTTSRequest = AleFenTTSRequest.builder()
                .accessToken(authTokenCache.getAuthToken(request.getTranslatorName(), aleFenParams, aleFenParams.getTokenKey()))
                .host(aleFenParams.getHost())
                .languageCode(request.getSourcesLanguageCode())
                .text(request.getData().toString())
                .voiceId(request.getVoiceName())
                .build();
        byte[] bytes = AleFenServer.textToVoice(aleFenTTSRequest);
        return bytes == null ? ChannelResponseModel.fail(request, params) : ChannelResponseModel.success(request, params, bytes);
    }
}
