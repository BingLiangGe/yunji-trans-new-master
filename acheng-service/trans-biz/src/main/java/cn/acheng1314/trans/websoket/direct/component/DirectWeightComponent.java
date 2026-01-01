package cn.acheng1314.trans.websoket.direct.component;


import acheng1314.cn.exceptions.BusinessException;
import cn.acheng1314.trans.cache.ChannelsLanguageCache;
import cn.acheng1314.trans.enums.TranslationModeEnum;
import cn.acheng1314.trans.enums.TranslatorNameEnum;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 直连通道选择
 */
@Component
public class DirectWeightComponent {

    @Autowired
    private ChannelsLanguageCache channelsLanguageCache;


    public TranslatorNameEnum election(Integer sourceLanguageId) {

        if (channelsLanguageCache.existLanguage(sourceLanguageId, TranslatorNameEnum.IFLYTEK, TranslationModeEnum.ASR)) {
            return TranslatorNameEnum.IFLYTEK;
        } else if (channelsLanguageCache.existLanguage(sourceLanguageId, TranslatorNameEnum.WANGYOU, TranslationModeEnum.ASR)) {
            return TranslatorNameEnum.WANGYOU;
        }
        throw new BusinessException("语言暂不支持");
    }

}
