package cn.acheng1314.trans.translation.election;

import acheng1314.cn.exceptions.BusinessException;
import cn.acheng1314.trans.enums.TranslationModeEnum;
import cn.acheng1314.trans.enums.TranslatorNameEnum;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @Title: 翻译通道选举公共组件
 * @Author: X-TAN
 * @Date: 2020/5/21 15:06
 */
@Slf4j
@Component
public class BaseElection {

    @Autowired
    private DefaultElection defaultElection;

    @Autowired
    private ElectionFilter electionFilter;

    public TranslatorNameEnum election(Integer sourceLanguageId, Integer targetLanguageId, TranslationModeEnum mode, String aAsrAudioFormat, List<TranslatorNameEnum> channelWeightList, Boolean hasToken) {

        //是否存在语种默认指定通道
        TranslatorNameEnum defaultTranslator = defaultElection.defaultElection(sourceLanguageId, targetLanguageId, mode, aAsrAudioFormat, channelWeightList);



        if (null != defaultTranslator) {
            log.info("该sourceLanguageId：{}，targetLanguageId:{},指定了【{}】默认通道:{}", sourceLanguageId, targetLanguageId, mode, defaultTranslator);
            if(defaultTranslator.equals(TranslatorNameEnum.WANGYOU) && !hasToken){
                log.info("该ASR请求未携带token跳过指定通道：{}", defaultTranslator);
            }else{
                return defaultTranslator;
            }
        }

        String msg = String.format("【翻译通道选举】-> 翻译通道%s不支持该语种的[%s]翻译。sourcesLanguageId:%d，targetLanguageId:%d", JSON.toJSONString(channelWeightList), mode.name(), sourceLanguageId, targetLanguageId);

        //按照渠道权重排行榜的顺序进行匹配
        //如果无默认的翻译服务提供者，则根据权重列表依次扫描具备条件的翻译服务提供者
        return channelWeightList.stream()
                .filter(item -> electionFilter.aAsrAudioFormatFilter(aAsrAudioFormat, mode, item))
                .filter(item -> electionFilter.languageFilter(sourceLanguageId, targetLanguageId, mode, item))
                .filter(item -> electionFilter.aleFenRuleFilter(sourceLanguageId, targetLanguageId, mode, item))
                .filter(item -> wyFilter(item, hasToken))
                .findFirst()
                .orElseThrow(() -> new BusinessException(msg));
    }

    /**
     * 网优过滤器
     * @param translatorName
     * @param hasToken
     * @return
     */
    private boolean wyFilter(TranslatorNameEnum translatorName, Boolean hasToken){
        if(!TranslatorNameEnum.WANGYOU.equals(translatorName)) return true;
        if(hasToken) return true;
        return false;
    }
}
