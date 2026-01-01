package cn.acheng1314.trans.cache;

import cn.acheng1314.trans.translation.common.constants.RedisPrefixKey;
import cn.acheng1314.trans.enums.TranslatorNameEnum;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.util.Optional;

/**
 * @Title: 实时转写通道控制缓存
 * @Author: X-TAN
 * @Date: 2020/4/10 19:11
 */
@Component
public class RealTimeTransferCache {

    @Autowired
    private StringRedisTemplate redisTemplate;

    /**
     * 当前正在使用的实时转写提供通道
     */
    private TranslatorNameEnum translatorName;

    /**
     * 初始化默认为有道实时转写翻译
     */
    public void init() {
        translatorName = TranslatorNameEnum.YOUDAO;
        redisTemplate.opsForValue().set(RedisPrefixKey.realTimeTransferTranslatorKey(), TranslatorNameEnum.YOUDAO.name());
    }

    /**
     * 获取当前使用的实时转写通道
     *
     * @return
     */
    public TranslatorNameEnum translatorName() {
        return Optional.ofNullable(translatorName)
                .orElseGet(() -> TranslatorNameEnum.getTranslatorName(redisTemplate.opsForValue().get(RedisPrefixKey.realTimeTransferTranslatorKey())));
    }

    /**
     * 变更当前使用的实时转写通道
     *
     * @param translatorName 转写通道
     */
    public void changeTranslator(TranslatorNameEnum translatorName) {
        this.translatorName = translatorName;
        redisTemplate.opsForValue().set(RedisPrefixKey.realTimeTransferTranslatorKey(), translatorName.name());
    }

    /**
     * 变更当前使用的实时转写通道
     *
     * @param translatorName 转写通道
     */
    public void changeTranslator(String translatorName) {
        changeTranslator(TranslatorNameEnum.getTranslatorName(translatorName));
    }
}
