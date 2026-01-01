package cn.acheng1314.trans.translation;

import acheng1314.cn.exceptions.BusinessException;
import cn.acheng1314.trans.cache.ChannelDeviceRegionCache;
import cn.acheng1314.trans.cache.ChannelWeightCache;
import cn.acheng1314.trans.enums.TranslationModeEnum;
import cn.acheng1314.trans.enums.TranslatorNameEnum;
import cn.acheng1314.trans.translation.election.BaseElection;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * @Title: 翻译者选举
 * @Author: X-TAN
 * @Date: 2020/4/13 09:52
 */
@Slf4j
@Service
public class TranslatorElection {

    @Autowired
    private BaseElection baseElection;

    @Autowired
    private ChannelWeightCache channelWeightCache;

    @Autowired
    private ChannelDeviceRegionCache channelDeviceRegionCache;

    public TranslatorNameEnum election(String deviceTag, TranslationModeEnum mode, Integer sourceLanguageId, Integer targetLanguageId, String aAsrAudioFormat) {
        return election(deviceTag, mode, sourceLanguageId, targetLanguageId, aAsrAudioFormat, false);
    }

    /**
     * 单翻译者选举
     *
     * @param mode             翻译类型
     * @param sourceLanguageId 源语种id
     * @param targetLanguageId 目标语种id
     * @param audioFormat      翻译类型为AASR（异步转写）时需要传入文件类型
     * @return
     */
    public TranslatorNameEnum election(String deviceTag, TranslationModeEnum mode, Integer sourceLanguageId, Integer targetLanguageId, String aAsrAudioFormat, Boolean hasToken) {

        //得到该渠道模式的渠道权重排行榜
        List<TranslatorNameEnum> channelWeightList = Optional.ofNullable(channelWeightCache.getChannelWeightList(mode))
                .orElseThrow(() -> new BusinessException("不存在翻译通道列表，请检查服务源配置是否存在问题。"));

        log.info("【{}】开始选举 -> 源语种id：{}，目标语种id：{}, 目前正在运行的权重列表：{}", mode, sourceLanguageId, targetLanguageId, JSON.toJSONString(channelWeightList));

        //是否存在绑定翻译通道
        List<TranslatorNameEnum> channels = channelDeviceRegionCache.getChannels(deviceTag);

        //如果存在渠道绑定翻译通道
        if (CollectionUtils.isNotEmpty(channels)) {
            //按照权重顺序来
            channelWeightList = channelWeightList.stream().filter(channels::contains).collect(Collectors.toList());
            log.info("【渠道绑定翻译通道获取】-> 查询是否存在绑定的翻译通道, deviceTag：{}, 切换绑定运行中的权重列表:{}", deviceTag, JSON.toJSONString(channelWeightList));
        }

        return baseElection.election(sourceLanguageId, targetLanguageId, mode, aAsrAudioFormat, channelWeightList, hasToken);
    }


    /**
     * 为ATS服务一次性选举出适配服务的多个个翻译者
     *
     * @param sourceLanguageId 源语种id
     * @param targetLanguageId 目标语种id
     * @return
     */
    public Map<TranslationModeEnum, TranslatorNameEnum> getTranslators(String deviceTag, Integer sourceLanguageId, Integer targetLanguageId) {
        //容量最大只有3个
        Map<TranslationModeEnum, TranslatorNameEnum> map = new HashMap<>(1 << 2);

        // 默认从ASR开始选举 ASR -> TT -> TTS 一次性选举3个翻译服务类型的渠道
        Stream.of(TranslationModeEnum.values())
                .forEach(mode -> {
                    if (TranslationModeEnum.ASR.equals(mode))
                        map.put(mode, election(deviceTag, mode, sourceLanguageId, sourceLanguageId, null));
                    if (TranslationModeEnum.TTS.equals(mode))
                        map.put(mode, election(deviceTag, mode, targetLanguageId, targetLanguageId, null));
                    if (TranslationModeEnum.TT.equals(mode))
                        map.put(mode, election(deviceTag, mode, sourceLanguageId, targetLanguageId, null));
                });
        return map;
    }
}
