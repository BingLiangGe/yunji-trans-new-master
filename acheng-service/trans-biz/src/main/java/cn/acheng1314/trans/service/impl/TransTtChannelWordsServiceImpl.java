package cn.acheng1314.trans.service.impl;

import cn.acheng1314.niu.NiuServer;
import cn.acheng1314.niu.model.WordsResponse;
import cn.acheng1314.niu.model.NiuAddWordsRequest;
import cn.acheng1314.trans.cache.ChannelAccountCache;
import cn.acheng1314.trans.cache.ChannelCache;
import cn.acheng1314.trans.cache.ChannelsLanguageCache;
import cn.acheng1314.trans.entity.TransTtChannelWords;
import cn.acheng1314.trans.entity.TransTtWords;
import cn.acheng1314.trans.mapper.TransTtChannelWordsMapper;
import cn.acheng1314.trans.service.ITransTtChannelWordsService;
import cn.acheng1314.trans.enums.TranslationModeEnum;
import cn.acheng1314.trans.enums.TranslatorNameEnum;
import cn.acheng1314.trans.translation.common.model.params.ChannelParams;
import cn.acheng1314.trans.translation.common.model.params.NiuParams;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @Title: TT翻译词典翻译通道服务
 * @Author: X-TAN
 * @Date: 2020/6/12 20:26
 */
@Service
public class TransTtChannelWordsServiceImpl extends ServiceImpl<TransTtChannelWordsMapper, TransTtChannelWords> implements ITransTtChannelWordsService {

    @Autowired
    private ChannelCache channelCache;

    @Autowired
    private ChannelsLanguageCache channelsLanguageCache;

    @Autowired
    private ChannelAccountCache channelAccountCache;

    @Async
    @Override
    public void addOrUpdate(Integer channelId, TransTtWords ttWords) {
        TranslatorNameEnum translatorName = channelCache.getChannel(channelId);

        //给所有账号添加
        if (TranslatorNameEnum.NIU.equals(translatorName)) {
            channelParams(translatorName).stream().map(params -> (NiuParams) params).forEach(params -> niuSave(channelId, params, ttWords));
        }
    }

    @Async
    @Override
    public void del(Integer wordId) {
        List<TransTtChannelWords> list = list(Wrappers.<TransTtChannelWords>lambdaQuery().eq(TransTtChannelWords::getWordId, wordId));
        //删除渠道方添加成功的记录
        list.stream().filter(item -> Boolean.TRUE.equals(item.getStatus())).forEach(item -> {
            TranslatorNameEnum translatorName = channelCache.getChannel(item.getChannelId());
            channelParams(translatorName).forEach(params -> del(item.getTopId(), translatorName, params));
        });

        //删除本地记录
        remove(Wrappers.<TransTtChannelWords>lambdaQuery().eq(TransTtChannelWords::getWordId, wordId));
    }

    /**
     * 翻译通道术语记录删除
     *
     * @param topId          翻译通道术语唯一标识
     * @param translatorName 翻译通道
     * @param params         翻译通道访问配置参数
     */
    private void del(String topId, TranslatorNameEnum translatorName, ChannelParams params) {
        if (TranslatorNameEnum.NIU.equals(translatorName)) {
            NiuServer.delWords(((NiuParams) params).getApiKey(), topId);
        }
    }


    /**
     * 给所有小牛账号新增词典
     *
     * @param channelId 通道id
     * @param params    参数id
     * @param ttWords   术语实体
     */
    private void niuSave(Integer channelId, NiuParams params, TransTtWords ttWords) {
        //查询是否存在该术语记录
        TransTtChannelWords channelWords = get(channelId, ttWords.getId(), params.getId());

        //如果术语已经存在，并且已经上送记录成功，则不进行上送
        if (null != channelWords && Boolean.TRUE.equals(channelWords.getStatus())) return;

        //否则请求翻译通道
        String[] codes = getLanguageCode(ttWords.getFromId(), ttWords.getToId(), TranslatorNameEnum.NIU);
        WordsResponse response = NiuServer.addWords(NiuAddWordsRequest.builder()
                .apiKey(params.getApiKey())
                .sourcesLanguageCode(codes[0])
                .targetLanguageCode(codes[1])
                .sourceText(ttWords.getFromText())
                .targetText(ttWords.getToText())
                .build()
        );

        //不存在则封装
        if (null == channelWords) {
            channelWords = TransTtChannelWords.channelWordsBuilder(ttWords.getId(), channelId, params.getId());
        }

        //设置状态和消息
        saveOrUpdate(channelWords.channelWordsToBuilder(response.getId(), response.getStatus(), response.getMsg()));
    }

    /**
     * 获取该翻译通道该翻译账号的术语录录入记录
     *
     * @param channelId 术语id
     * @param wordId    通道id
     * @param paramId   参数id
     * @return
     */
    private TransTtChannelWords get(Integer channelId, Integer wordId, Integer paramId) {
        //如果术语上送记录已经存在
        return getOne(Wrappers.<TransTtChannelWords>lambdaQuery()
                .eq(TransTtChannelWords::getChannelId, channelId)
                .eq(TransTtChannelWords::getWordId, wordId)
                .eq(TransTtChannelWords::getPropertyId, paramId)
        );
    }


    /**
     * 获取翻译通道语言code
     *
     * @param fromId         语言id
     * @param toId           语言id
     * @param translatorName 翻译者
     * @return
     */
    private String[] getLanguageCode(Integer fromId, Integer toId, TranslatorNameEnum translatorName) {
        String sourceLanguageCode = channelsLanguageCache.getLanguageCode(fromId, translatorName, TranslationModeEnum.TT);
        String targetLanguageCode = channelsLanguageCache.getLanguageCode(toId, translatorName, TranslationModeEnum.TT);
        return new String[]{sourceLanguageCode, targetLanguageCode};
    }

    /**
     * 获取选择通道的所有配置参数
     *
     * @param translatorName 翻译者
     * @return
     */
    private List<ChannelParams> channelParams(TranslatorNameEnum translatorName) {
        return channelAccountCache.channelParamsList(translatorName, TranslationModeEnum.TT);
    }

}
