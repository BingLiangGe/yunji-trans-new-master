package cn.acheng1314.trans.translation.election;

import cn.acheng1314.trans.cache.ChannelCache;
import cn.acheng1314.trans.cache.ChannelsLanguageCache;
import cn.acheng1314.trans.cache.DefaultElectionEnabledCache;
import cn.acheng1314.trans.entity.TransDefault;
import cn.acheng1314.trans.mapper.TransTtsDefaultMapper;
import cn.acheng1314.trans.enums.TranslationModeEnum;
import cn.acheng1314.trans.enums.TranslatorNameEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @Title: 翻译者默认选举服务
 * @Author: X-TAN
 * @Date: 2020/5/16 11:34
 */
@Slf4j
@Component
public class DefaultElection {

    @Autowired
    private TransTtsDefaultMapper transTtsDefaultMapper;

    @Autowired
    private ChannelCache channelCache;

    @Autowired
    private ChannelsLanguageCache channelsLanguageCache;

    @Autowired
    private DefaultElectionEnabledCache defaultElectionEnabledCache;

    @Autowired
    private ElectionFilter electionFilter;

    /**
     * 默认选举
     *
     * @param sourceLanguageId  源语言id
     * @param targetLanguageId  目标语言id
     * @param mode              翻译类型
     * @param channelWeightList 权重列表
     * @return
     */
    public TranslatorNameEnum defaultElection(Integer sourceLanguageId, Integer targetLanguageId, TranslationModeEnum mode, String audioFormat, List<TranslatorNameEnum> channelWeightList) {

        //语种指定默认翻译通道开关如果是关闭的，则不走以下的默认获取逻辑，托管给后面的逻辑进行翻译通道选举
        if (!defaultElectionEnabledCache.enabled()) return null;

        // 如果是TT服务
        // 则先查询目标语言是否存在默认指定翻译通道，如果目标语言存在指定翻译通道，且该翻译通道支持源语言，则使用该翻译通道
        if (mode.equals(TranslationModeEnum.TT)) {
            TranslatorNameEnum targetSupport = languageElection(targetLanguageId, sourceLanguageId, mode, audioFormat, channelWeightList);
            if (null != targetSupport) return targetSupport;
        }

        //查询源语言是否指定了默认翻译通道
        return languageElection(sourceLanguageId, targetLanguageId, mode, audioFormat, channelWeightList);
    }


    /**
     * @param sourceLanguageId  源语言id
     * @param targetLanguageId  目标语言id
     * @param mode              服务类型
     * @param channelWeightList 权重列表
     * @return
     */
    private TranslatorNameEnum languageElection(Integer sourceLanguageId, Integer targetLanguageId, TranslationModeEnum mode, String audioFormat, List<TranslatorNameEnum> channelWeightList) {

        //查询源语种的默认指定翻译通道
        TransDefault transDefaultModel = transTtsDefaultMapper.queryDefaultLanguageSupport(sourceLanguageId, mode.name().toLowerCase());

        //如果没有默认指定的翻译通道，返回空
        if (null == transDefaultModel) return null;

        //转换翻译通道为通道枚举
        TranslatorNameEnum translatorName = channelCache.getChannel(transDefaultModel.getChannelId());

        //如果该默认翻译通道不可用，返回空
        if (!channelWeightList.contains(translatorName)) return null;

        //查看源语言在该默认指定翻译通道的支持
        boolean sourceLanguageExist = channelsLanguageCache.existLanguage(sourceLanguageId, translatorName, mode);

        //如果是异步转写，需要文件格式也支持
        if (TranslationModeEnum.AASR.equals(mode)
                && sourceLanguageExist
                && channelCache.getAAsrFormats(translatorName).contains(audioFormat)) {
            return translatorName;
        }

        //如果是非TT翻译模式,并且源语种被默认翻译通道支持，则返回该翻译通道
        if (!TranslationModeEnum.TT.equals(mode) && sourceLanguageExist) {
            return translatorName;
        }

        //如果是TT翻译模式，且默认翻译通道支持源语言,并且支持目标语言，则返回该翻译通道
        //如果是ALEFEN通道，通道的规则是否可以通过
        if (TranslationModeEnum.TT.equals(mode)
                && sourceLanguageExist
                && channelsLanguageCache.existLanguage(targetLanguageId, translatorName, mode)
                && electionFilter.aleFenRuleFilter(sourceLanguageId, targetLanguageId, mode, translatorName)) {
            return translatorName;
        }
        return null;
    }

}
