package cn.acheng1314.trans.translation.translate.translators;


import acheng1314.cn.exceptions.BusinessException;
import cn.acheng1314.google.GoogleServer;
import cn.acheng1314.google.model.GoogleTTRequest;
import cn.acheng1314.trans.translation.translate.TranslatorService;
import cn.acheng1314.trans.translation.common.annotation.Property;
import cn.acheng1314.trans.translation.common.model.ChannelRequestParamsModel;
import cn.acheng1314.trans.translation.common.model.ChannelResponseModel;
import cn.acheng1314.trans.translation.common.model.basics.TranslateChannelRequestModel;
import cn.acheng1314.trans.translation.common.model.params.GoogleParams;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.util.Optional;

/**
 * @Title: 谷歌翻译基层
 * @Author: X-TAN
 * @Date: 2020/4/2 17:36
 */
@Slf4j
@Component
public class GoogleTranslator implements TranslatorService {

    @Property
    @Override
    public ChannelResponseModel textToText(TranslateChannelRequestModel request, ChannelRequestParamsModel params) {
        GoogleParams googleParams = (GoogleParams) params.getParams();
        log.info("Google -> [TT] -> host：{}, apiKey：{}",googleParams.getHost(),googleParams.getKey());
        //封装参数
        GoogleTTRequest googleTTRequest = GoogleTTRequest.builder()
                .host(googleParams.getHost())
                .key(googleParams.getKey())
                .targetLanguageCode(request.getTargetLanguageCode())
                .text(request.getData().toString())
                .build();
        //访问谷歌翻译服务
        String result = GoogleServer.textToText(googleTTRequest);
        //log.info("【GOOGLE-TT】返回结果：{}", result);
        JSONObject googleJsonObj = JSONObject.parseObject(result);
        //校验返回结果
        String errorCode = googleJsonObj.getString("error");
        if (StringUtils.isNotBlank(errorCode)) {
            return ChannelResponseModel.fail(request, params, errorCode, "翻译失败");
        }
        //解析返回结果
        JSONArray dataList = googleJsonObj.getJSONObject("data").getJSONArray("translations");
        JSONObject jsonObject = (JSONObject) Optional.ofNullable(dataList)
                .orElseThrow(() -> new BusinessException("翻译失败，GOOGLE未返回翻译结果"))
                .stream()
                .findFirst()
                .get();
        return ChannelResponseModel.success(request, params, jsonObject.getString("translatedText"));
    }

    @Override
    public ChannelResponseModel voiceToText(TranslateChannelRequestModel request, ChannelRequestParamsModel params) {
        String result = GoogleServer.voiceToText(request.getSourcesLanguageCode(), (byte[]) request.getData(), request.getAudioFormat());
        return StringUtils.isNotBlank(result) ? ChannelResponseModel.success(request, result) : ChannelResponseModel.fail(request);
    }

    @Override
    public ChannelResponseModel textToVoice(TranslateChannelRequestModel request, ChannelRequestParamsModel params) {
        byte[] bytes = GoogleServer.textToVoice(request.getData().toString(), request.getSourcesLanguageCode(), request.getTtsGender().getGoogle(), request.getAudioFormat());
        return bytes == null ? ChannelResponseModel.fail(request) : ChannelResponseModel.success(request, bytes);
    }
}
