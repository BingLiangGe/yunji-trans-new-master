package cn.acheng1314.trans.translation.election;

import cn.acheng1314.trans.cache.ChannelCache;
import cn.acheng1314.trans.cache.ChannelsLanguageCache;
import cn.acheng1314.trans.enums.TranslationModeEnum;
import cn.acheng1314.trans.enums.TranslatorNameEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * @Title: 选举过滤器
 * @Author: X-TAN
 * @Date: 2020/5/16 11:30
 */
@Slf4j
@Component
public class ElectionFilter {

    @Autowired
    private ChannelsLanguageCache channelsLanguageCache;

    @Autowired
    private ChannelCache channelCache;


    /**
     * 过滤
     * 是否拥有翻译对应源语种与目标语种的能力
     *
     * @param sourceLanguageId 源语种id
     * @param targetLanguageId 目标语种id
     * @param mode             翻译类型
     * @param translatorName   翻译服务提供者
     * @return
     */
    public boolean languageFilter(Integer sourceLanguageId, Integer targetLanguageId, TranslationModeEnum mode, TranslatorNameEnum translatorName) {

        boolean sourcesLanguage = channelsLanguageCache.existLanguage(sourceLanguageId, translatorName, mode);
        //如果是TT模式需要查询一下目标语言与翻译服务是否支持
        if (TranslationModeEnum.TT.equals(mode)) {
            boolean targetLanguage = channelsLanguageCache.existLanguage(targetLanguageId, translatorName, mode);
            return sourcesLanguage && targetLanguage;
        }
        //非TT翻译服务只需要查询源语言与翻译服务是否支持
        return sourcesLanguage;
    }

    /**
     * 如果是异步转写，文件格式是否支持
     *
     * @param mode
     * @param translatorName
     * @param audioFormat
     * @return
     */
    public boolean aAsrAudioFormatFilter(String audioFormat, TranslationModeEnum mode, TranslatorNameEnum translatorName) {
        if (TranslationModeEnum.AASR.equals(mode))
            return channelCache.getAAsrFormats(translatorName).contains(audioFormat);
        return true;
    }


    /**
     * aleFen过滤（TT翻译，必须在源语言和目标语言中拥有中文或者英文至少一种）
     * 是否拥有翻译对应源语种与目标语种的能力
     *
     * @param sourceLanguageId 源语种id
     * @param targetLanguageId 目标语种id
     * @param mode             翻译类型
     * @param translatorName   翻译服务提供者
     * @return
     */
    public boolean aleFenRuleFilter(Integer sourceLanguageId, Integer targetLanguageId, TranslationModeEnum mode, TranslatorNameEnum translatorName) {

        //如果不是ALEFEN通道直接返回true
        if (!TranslatorNameEnum.ALEFEN.equals(translatorName)) {
            return true;
        }

        //1.是否在TT文本翻译中包含中文或者英文至少一种
        boolean hasOneChineseOrEnglish = false;

        //2.源语言不等于目标语言
        boolean sourceNotEqTarget = false;

        String chineseCode = "zh-cn";
        String englishCode = "en";

        //在TT文本翻译中
        if (TranslationModeEnum.TT.equals(mode)) {
            String source = channelsLanguageCache.getLanguageModel(sourceLanguageId, translatorName, mode).getLanguageCode();
            String target = channelsLanguageCache.getLanguageModel(targetLanguageId, translatorName, mode).getLanguageCode();

            //包含中文或者英文至少一种
            if (chineseCode.equals(source) || chineseCode.equals(target) || source.contains(englishCode) || target.contains(englishCode)) {
                hasOneChineseOrEnglish = true;
            }

            //源语言不等于目标语言
            if (!sourceLanguageId.equals(targetLanguageId)) {
                sourceNotEqTarget = true;
            }
        }

        return hasOneChineseOrEnglish && sourceNotEqTarget;
    }
}
