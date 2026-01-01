package cn.acheng1314.trans.translation.translate.translators;

import cn.acheng1314.trans.enums.BaiDuAudioFormatEnum;
import acheng1314.cn.util.SnowFlake;
import cn.acheng1314.baidu.BaiduServer;
import cn.acheng1314.baidu.enums.AsrFileType;
import cn.acheng1314.baidu.model.BaiDuTTRequest;
import cn.acheng1314.baidu.model.BaiDuTTSRequest;
import cn.acheng1314.trans.cache.token.AuthTokenCache;
import cn.acheng1314.trans.translation.translate.TranslatorService;
import cn.acheng1314.trans.translation.common.annotation.Property;
import cn.acheng1314.trans.translation.common.model.ChannelRequestParamsModel;
import cn.acheng1314.trans.translation.common.model.ChannelResponseModel;
import cn.acheng1314.trans.translation.common.model.basics.TranslateChannelRequestModel;
import cn.acheng1314.trans.translation.common.model.params.BaiDuParams;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.stream.Collectors;

/**
 * @Title: 百度翻译基层
 * @Author: X-TAN
 * @Date: 2020/4/2 17:36
 */
@Slf4j
@Component
public class BaiDuTranslator implements TranslatorService {

    @Autowired
    private AuthTokenCache authTokenCache;

    @Property
    @Override
    public ChannelResponseModel textToText(TranslateChannelRequestModel request, ChannelRequestParamsModel params) {
        BaiDuParams baiDuParams = (BaiDuParams) params.getParams();
        log.info("BAIDU -> [TT] -> host：{}, apiKey：{}",baiDuParams.getHost(),baiDuParams.getApiKey());
        BaiDuTTRequest baiDuTTRequest = BaiDuTTRequest.builder()
                .appId(baiDuParams.getAppId())
                .securityKey(baiDuParams.getSecurityKey())
                .host(baiDuParams.getHost())
                .sourcesLanguageCode(request.getSourcesLanguageCode())
                .targetLanguageCode(request.getTargetLanguageCode())
                .text(request.getData().toString())
                .build();
        String result = BaiduServer.textToText(baiDuTTRequest);
        JSONObject jsonObject = JSON.parseObject(result);
        String code = jsonObject.getString("error_code");
        if (StringUtils.isNotBlank(code)) {
            return ChannelResponseModel.fail(request, params, code, jsonObject.getString("error_msg"));
        }
        JSONObject successJson = (JSONObject) jsonObject.getJSONArray("trans_result").get(0);
        return ChannelResponseModel.success(request, params, successJson.getString("dst"));
    }

    @Property
    @Override
    public ChannelResponseModel voiceToText(TranslateChannelRequestModel request, ChannelRequestParamsModel params) {
        BaiDuParams baiDuParams = (BaiDuParams) params.getParams();
        String authToken = authTokenCache.getAuthToken(request.getTranslatorName(), baiDuParams, baiDuParams.getTokenKey());
        String result = BaiduServer.voiceToText(baiDuParams.getHost()
                , authToken
                , String.format("baidu-asr-%s", SnowFlake.nextId())
                , request.getSourcesLanguageCode()
                , AsrFileType.PCM
                , (byte[]) request.getData());

        //{"corpus_no":"6835865487189267600","err_msg":"success.","err_no":0,"result":["小学的钟声响起了。"],"sn":"130943676611591598960"}

        JSONObject jsonObject = JSON.parseObject(result);
        Integer err_no = jsonObject.getInteger("err_no");

        //失败
        if (0 != err_no) {
            return ChannelResponseModel.fail(request, params, err_no.toString(), jsonObject.getString("err_msg"));
        }
        //成功组装参数
        String resultText = jsonObject.getJSONArray("result")
                .stream()
                .map(Object::toString)
                .collect(Collectors.joining(","));
        return ChannelResponseModel.success(request, params, resultText);
    }

    @Property
    @Override
    public ChannelResponseModel textToVoice(TranslateChannelRequestModel request, ChannelRequestParamsModel params) {
        BaiDuParams baiDuParams = (BaiDuParams) params.getParams();
        BaiDuTTSRequest zh = BaiDuTTSRequest.builder()
                .token(authTokenCache.getAuthToken(request.getTranslatorName(), baiDuParams, baiDuParams.getTokenKey()))
                .host(baiDuParams.getHost())
                .languageCode(request.getSourcesLanguageCode())
                .text(request.getData().toString())
                .per(request.getTtsGender().getBaidu())
                .aue(BaiDuAudioFormatEnum.getEnum(request.getAudioFormat().getValue()).getValue())
                .build();
        byte[] bytes = BaiduServer.textToVoice(zh);
        return bytes == null ? ChannelResponseModel.fail(request, params) : ChannelResponseModel.success(request, params, bytes);
    }
}
