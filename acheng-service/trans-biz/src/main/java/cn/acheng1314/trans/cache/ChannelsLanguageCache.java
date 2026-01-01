package cn.acheng1314.trans.cache;

import cn.acheng1314.trans.entity.TransLangChannels;
import cn.acheng1314.trans.mapper.TransChannelsMapper;
import cn.acheng1314.trans.translation.common.constants.RedisPackagePrefixKey;
import cn.acheng1314.trans.translation.common.constants.RedisPrefixKey;
import cn.acheng1314.trans.enums.TranslationModeEnum;
import cn.acheng1314.trans.enums.TranslatorNameEnum;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.stream.Stream;

/**
 * @Title: 翻译者翻译信息查询基于缓存或DB的封装
 * @Author: X-TAN
 * @Date: 2020/4/16 12:25
 */
@Component
@Slf4j
public class ChannelsLanguageCache {

    @Autowired
    private TransChannelsMapper transChannelsMapper;

    @Autowired
    private ChannelCache channelCache;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    //渠道对应语种支持表中asr服务的字段名前缀为st 例如t_trans_lang_google
    public static final String ASR_TABLE_FIELD_NAME = "st";


    /**
     * 获取语言code
     *
     * @param languageId     语种id
     * @param translatorName 翻译服务提供者
     * @param mode           翻译类型
     * @return
     */
    public String getLanguageCode(Integer languageId, TranslatorNameEnum translatorName, TranslationModeEnum mode) {
        TransLangChannels languageModel = getLanguageModel(languageId, translatorName, mode);
        return null != languageModel ? languageModel.getLanguageCode() : null;
    }

    /**
     * 获取语言缓存
     *
     * @param languageId     语种id
     * @param translatorName 翻译服务提供者
     * @param mode           翻译类型
     * @return
     */
    public TransLangChannels getLanguageModel(Integer languageId, TranslatorNameEnum translatorName, TranslationModeEnum mode) {
        String dbName = channelCache.getDBName(translatorName);
        TransLangChannels model;
        String modeParam = mode.equals(TranslationModeEnum.ASR) ? ASR_TABLE_FIELD_NAME : mode.name().toLowerCase();
        Object obj = redisTemplate.opsForHash().get(RedisPrefixKey.channelLanguageMapKey(mode, dbName), languageId.toString());
        //如果redis不存在，则查库，并且塞一份缓存进入redis
        if (obj == null) {
            model = transChannelsMapper.getModel(languageId, modeParam, dbName);
            Optional.ofNullable(model)
                    .filter(item -> StringUtils.isNotBlank(item.getLanguageCode()))
                    .ifPresent(item -> redisTemplate.opsForHash().put(RedisPrefixKey.channelLanguageMapKey(mode, dbName), languageId.toString(), item));
        } else {
            model = (TransLangChannels) obj;
        }
        return model;
    }

    /**
     * 是否存在支持的该语言
     *
     * @param languageId     语种id
     * @param translatorName 翻译服务提供者
     * @param mode           翻译类型
     * @return
     */
    public boolean existLanguage(Integer languageId, TranslatorNameEnum translatorName, TranslationModeEnum mode) {
        String dbName = channelCache.getDBName(translatorName);
        String modeParam = mode.equals(TranslationModeEnum.ASR) ? ASR_TABLE_FIELD_NAME : mode.name().toLowerCase();
        Boolean hasKey = redisTemplate.opsForHash().hasKey(RedisPrefixKey.channelLanguageMapKey(mode, dbName), languageId.toString());
        if (Boolean.TRUE.equals(hasKey)) {
            log.info("语言查询成功 操作类型:{}, 语言id:{}, 翻译者为{}", mode.name(), languageId, translatorName.name());
            return true;
        }
        //如果redis不存在查一次库
        TransLangChannels model = transChannelsMapper.getModel(languageId, modeParam, dbName);
        if (null != model && StringUtils.isNotBlank(model.getLanguageCode())) {
            redisTemplate.opsForHash().put(RedisPrefixKey.channelLanguageMapKey(mode, dbName), languageId.toString(), model);
            log.info("语言查询成功 保存redis记录 操作类型:{}, 语言id:{}, 翻译者为{}", mode.name(), languageId, translatorName.name());
            return true;
        }
        log.info("语言查询失败 操作类型:{}, 语言id{}:, 翻译者为{}", mode.name(), languageId,translatorName.name());
        return false;
    }

    public static void main(String[] args) {
        String t_trans_lang_iflytek = RedisPrefixKey.channelLanguageMapKey(TranslationModeEnum.ASR, "t_trans_lang_iflytek");
        System.out.println(t_trans_lang_iflytek);
    }

    /**
     * 删除语种默认支持翻译通道缓存
     *
     * @param languageId
     */
    public void removeDefaultLanguageCache(Integer languageId) {
        Stream.of(TranslationModeEnum.values()).forEach(mode -> {
            String key = String.format("%s::SimpleKey [%d,%s]", RedisPackagePrefixKey.DEFAULT_LANGUAGE, languageId, mode.name().toLowerCase());
            redisTemplate.delete(key);
        });
    }

    /**
     * 通道是否支持该语言
     *
     * @param translatorName   翻译者
     * @param mode             翻译类型
     * @param sourceLanguageId 源语言id
     * @param targetLanguageId 目标语言id
     * @return
     */
    public boolean existLanguage(TranslatorNameEnum translatorName, TranslationModeEnum mode, Integer sourceLanguageId, Integer targetLanguageId) {
        boolean fromExist = existLanguage(sourceLanguageId, translatorName, mode);

        if (TranslationModeEnum.TT.equals(mode)) {
            return fromExist && existLanguage(targetLanguageId, translatorName, mode);
        }
        return fromExist;
    }

}
