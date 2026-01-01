package cn.acheng1314.trans.translation.translate.translators;

import cn.acheng1314.microsoft.MicrosoftASRServer;
import cn.acheng1314.microsoft.MicrosoftServer;
import cn.acheng1314.microsoft.model.MicrosoftTTRequest;
import cn.acheng1314.microsoft.model.MicrosoftTTSRequest;
import cn.acheng1314.trans.cache.token.AuthTokenCache;
import cn.acheng1314.trans.translation.translate.TranslatorService;
import cn.acheng1314.trans.translation.common.annotation.Property;
import cn.acheng1314.trans.translation.common.model.ChannelRequestParamsModel;
import cn.acheng1314.trans.translation.common.model.ChannelResponseModel;
import cn.acheng1314.trans.translation.common.model.basics.TranslateChannelRequestModel;
import cn.acheng1314.trans.translation.common.model.params.MicrosoftParams;
import com.alibaba.fastjson.JSONObject;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.ByteArrayInputStream;
import java.io.InputStream;

/**
 * @Title: 微软翻译基层
 * @Author: X-TAN
 * @Date: 2020/4/2 17:36
 */
@Slf4j
@Component
public class MicrosoftTranslator implements TranslatorService {

    @Autowired
    private AuthTokenCache authTokenCache;

    @Autowired
    private MicrosoftASRServer microsoftASRServer;

    @Property
    @Override
    public ChannelResponseModel textToText(TranslateChannelRequestModel request, ChannelRequestParamsModel params) {
        MicrosoftParams microsoftParams = (MicrosoftParams) params.getParams();
        log.info("Microsoft -> [TT] -> host：{}, apiKey：{}",microsoftParams.getHost(),microsoftParams.getAppKey());
        MicrosoftTTRequest microsoftTTRequest = MicrosoftTTRequest.builder()
                .sourcesLanguageCode(request.getSourcesLanguageCode())
                .targetLanguageCode(request.getTargetLanguageCode())
                .text(request.getData().toString())
                .build();
        String result = MicrosoftServer.textToText(microsoftParams.getHost(), microsoftParams.getSubscriptionKey(), microsoftTTRequest);
        //如果返回的数据不存在中括号则无法识别返回
        if (result.charAt(0) != '[') return ChannelResponseModel.fail(request, params);
        //中括号中是一串json可以解析
        result = result.substring(1, result.length() - 1);
        JSONObject resultJson = JSONObject.parseObject(result);
        //如果返回了错误码则是翻译失败
        String errorCode = resultJson.getString("error");
        if (StringUtils.isNotBlank(errorCode)) return ChannelResponseModel.fail(request, params, errorCode, "翻译失败");
        //翻译成功，得到翻译结果 [{"translations":[{"text":"I'm Chinese.","to":"en"}]}]
        JSONObject resultDataJSON = (JSONObject) resultJson.getJSONArray("translations").get(0);
        return ChannelResponseModel.success(request, params, resultDataJSON.getString("text"));
    }

    @Property
    @Override
    public ChannelResponseModel voiceToText(TranslateChannelRequestModel request, ChannelRequestParamsModel params) {
        InputStream inputStream = new ByteArrayInputStream((byte[]) request.getData());
        MicrosoftParams microsoftParams = (MicrosoftParams) params.getParams();
        String result = microsoftASRServer.voiceToText(microsoftParams.getRegion(), microsoftParams.getSpeechSubscriptionKey(), request.getSourcesLanguageCode(), inputStream, request.getAudioFormat());
        return StringUtils.isBlank(result) ? ChannelResponseModel.fail(request, params) : ChannelResponseModel.success(request, params, result);
    }

    @Property
    @SneakyThrows
    @Override
    public ChannelResponseModel textToVoice(TranslateChannelRequestModel request, ChannelRequestParamsModel params) {
        MicrosoftParams microsoftParams = (MicrosoftParams) params.getParams();
        String token = authTokenCache.getAuthToken(request.getTranslatorName(), microsoftParams, microsoftParams.getSpeechSubscriptionKey());
        if (token == null) return ChannelResponseModel.fail(request, params, null, "未查询到token，翻译失败");
        MicrosoftTTSRequest microsoftTTSRequest = MicrosoftTTSRequest.builder()
                .gender(request.getTtsGender().getMicrosoft())
                .languageCode(request.getSourcesLanguageCode())
                .text(request.getData().toString())
                .voiceName(request.getVoiceName())
                .build();
        byte[] bytes = MicrosoftServer.textToVoice(microsoftParams.getHost(), token, microsoftTTSRequest);
        return bytes == null ? ChannelResponseModel.fail(request, params) : ChannelResponseModel.success(request, params, bytes);
    }
}
