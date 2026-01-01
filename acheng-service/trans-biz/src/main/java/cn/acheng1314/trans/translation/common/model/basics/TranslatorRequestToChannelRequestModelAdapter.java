package cn.acheng1314.trans.translation.common.model.basics;

import cn.acheng1314.trans.cache.ChannelCache;
import cn.acheng1314.trans.cache.ChannelsLanguageCache;
import cn.acheng1314.trans.entity.TransLangChannels;
import cn.acheng1314.trans.enums.TranslationModeEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * @Title: 翻译请求实体转换渠道请求实体适配器
 * @Author: X-TAN
 * @Date: 2020/4/15 20:42
 */
@Component
@Slf4j
public class TranslatorRequestToChannelRequestModelAdapter {

    @Autowired
    private ChannelsLanguageCache channelsLanguageCache;

    @Autowired
    private ChannelCache channelCache;

    public TranslateChannelRequestModel adapted(TranslateRequestModel request) {
        return request.getTranslationMode().equals(TranslationModeEnum.TT)
                ? conventByTT(request, request.getTranslationMode())
                : convent(request, request.getTranslationMode());
    }

    /**
     * 参数适配
     * TTS,ASR服务模式
     *
     * @param request 外部请求参数
     * @param mode    翻译服务类型名称
     * @return
     */
    private TranslateChannelRequestModel convent(TranslateRequestModel request, TranslationModeEnum mode) {
        TransLangChannels model = channelsLanguageCache.getLanguageModel(request.getSourcesLanguageId(), request.getTranslator(), mode);
        TranslateChannelRequestModel translateChannelRequestModel = new TranslateChannelRequestModel();
        translateChannelRequestModel.setAudioFormat(request.getAudioFormat());
        translateChannelRequestModel.setTranslatorName(request.getTranslator());
        translateChannelRequestModel.setRequestId(request.getRequestId());
        translateChannelRequestModel.setTranslationMode(request.getTranslationMode());
        translateChannelRequestModel.setSourcesLanguageCode(model.getLanguageCode());
        translateChannelRequestModel.setTtsGender(request.getTtsGender());
        translateChannelRequestModel.setVoiceName(model.getVoiceName());
        translateChannelRequestModel.setData(request.getData());
        return translateChannelRequestModel;
    }

    /**
     * 参数适配
     * TT服务模式
     *
     * @param request 外部请求参数
     * @param mode    翻译服务类型名称
     * @return
     */
    private TranslateChannelRequestModel conventByTT(TranslateRequestModel request, TranslationModeEnum mode) {
        TransLangChannels sourcesModel = channelsLanguageCache.getLanguageModel(request.getSourcesLanguageId(), request.getTranslator(), mode);
        TransLangChannels targetModel = channelsLanguageCache.getLanguageModel(request.getTargetLanguageId(), request.getTranslator(), mode);

        TranslateChannelRequestModel translateChannelRequestModel = new TranslateChannelRequestModel();
        translateChannelRequestModel.setTranslatorName(request.getTranslator());
        translateChannelRequestModel.setRequestId(request.getRequestId());
        translateChannelRequestModel.setTranslationMode(request.getTranslationMode());
        translateChannelRequestModel.setSourcesLanguageCode(sourcesModel.getLanguageCode());
        translateChannelRequestModel.setTargetLanguageCode(targetModel.getLanguageCode());
        translateChannelRequestModel.setData(request.getData());
        return translateChannelRequestModel;
    }
}
