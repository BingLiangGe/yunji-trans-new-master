package cn.acheng1314.trans.translation.translate.translators;

import acheng1314.cn.util.Pcm2Wav;
import cn.acheng1314.trans.translation.translate.TranslatorService;
import cn.acheng1314.trans.translation.common.annotation.Property;
import acheng1314.cn.enums.AudioRateEnum;
import cn.acheng1314.trans.translation.common.model.ChannelRequestParamsModel;
import cn.acheng1314.trans.translation.common.model.ChannelResponseModel;
import cn.acheng1314.trans.translation.common.model.basics.TranslateChannelRequestModel;
import cn.acheng1314.trans.translation.common.model.params.YouDaoParams;
import cn.acheng1314.youdao.YouDaoServer;
import cn.acheng1314.youdao.model.YouDaoASRRequest;
import cn.acheng1314.youdao.model.YouDaoTTRequest;
import cn.acheng1314.youdao.model.YouDaoTTSRequest;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Base64;
import java.util.stream.Collectors;

/**
 * @Title: 有道翻译基层
 * @Author: X-TAN
 * @Date: 2020/4/2 17:36
 */
@Slf4j
@Component
public class YouDaoTranslator implements TranslatorService {

    @Property
    @Override
    public ChannelResponseModel textToText(TranslateChannelRequestModel request, ChannelRequestParamsModel params) {
        YouDaoParams youDaoParams = (YouDaoParams) params.getParams();
        log.info("YouDao -> [TT] -> host：{}, apiKey：{}");
        YouDaoTTRequest youDaoTTRequest = YouDaoTTRequest.builder()
                .host(youDaoParams.getHost())
                .appKey(youDaoParams.getAppKey())
                .subscriptionKey(youDaoParams.getSubscriptionKey())
                .sourcesLanguageCode(request.getSourcesLanguageCode())
                .targetLanguageCode(request.getTargetLanguageCode())
                .text(request.getData().toString())
                .build();
        String result = YouDaoServer.textToText(youDaoTTRequest);
        JSONObject resultJson = JSON.parseObject(result);
        String code = resultJson.getString("errorCode");
        if (!"0".equals(code)) return ChannelResponseModel.fail(request, params, code, "翻译失败");
        String successResult = resultJson.getJSONArray("translation").stream().map(Object::toString).collect(Collectors.joining(""));
        return ChannelResponseModel.success(request, params, successResult);
    }

    @SneakyThrows
    @Property
    @Override
    public ChannelResponseModel voiceToText(TranslateChannelRequestModel request, ChannelRequestParamsModel params) {
        byte[] wav = Pcm2Wav.parse((byte[]) request.getData(), AudioRateEnum.RATE_16000.getRate());
        YouDaoParams youDaoParams = (YouDaoParams) params.getParams();
        YouDaoASRRequest youDaoASRRequest = YouDaoASRRequest.builder()
                .host(youDaoParams.getHost())
                .appKey(youDaoParams.getAppKey())
                .subscriptionKey(youDaoParams.getSubscriptionKey())
                .languageCode(request.getSourcesLanguageCode())
                .voice(Base64.getEncoder().encodeToString(wav))
                .build();
        String result = YouDaoServer.voiceToText(youDaoASRRequest);
        JSONObject youDaoAsrResult = JSONObject.parseObject(result);
        String code = youDaoAsrResult.getString("errorCode");
        if (!"0".equals(code)) return ChannelResponseModel.fail(request, params, code, "翻译失败");
        StringBuilder sb = new StringBuilder();
        JSONArray array = youDaoAsrResult.getJSONArray("result");
        for (Object results : array) {
            sb.append(results.toString());
        }
        return ChannelResponseModel.success(request, params, sb.toString());
    }

    @Property
    @Override
    public ChannelResponseModel textToVoice(TranslateChannelRequestModel request, ChannelRequestParamsModel params) {
        YouDaoParams youDaoParams = (YouDaoParams) params.getParams();
        YouDaoTTSRequest youDaoTTSRequest = YouDaoTTSRequest.builder()
                .host(youDaoParams.getHost())
                .appKey(youDaoParams.getAppKey())
                .subscriptionKey(youDaoParams.getSubscriptionKey())
                .languageCode(request.getSourcesLanguageCode())
                .gender(request.getTtsGender().getYouDao())
                .text(request.getData().toString())
                .build();
        byte[] result = YouDaoServer.textToVoice(youDaoTTSRequest);
        return result == null ? ChannelResponseModel.fail(request, params) : ChannelResponseModel.success(request, params, result);
    }
}
