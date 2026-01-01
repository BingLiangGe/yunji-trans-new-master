package cn.acheng1314.trans.cache;

import cn.acheng1314.trans.entity.TransAsrWarmUp;
import cn.acheng1314.trans.mapper.TransAsrWarmUpMapper;
import cn.acheng1314.trans.translation.common.constants.RedisPrefixKey;
import cn.acheng1314.trans.enums.TranslationModeEnum;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @Title: ASR预热数据加载进入缓存
 * @Author: X-TAN
 * @Date: 2020/5/15 15:56
 */
@Component
public class ChannelASRWarmUpDataCache {

    @Autowired
    private TransAsrWarmUpMapper transAsrWarmUpMapper;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    public void init() {
        if (Boolean.FALSE.equals(redisTemplate.hasKey(RedisPrefixKey.warmUpDataMapKey(TranslationModeEnum.ASR)))) {
            List<TransAsrWarmUp> transAsrWarmUps = transAsrWarmUpMapper.selectList(null);
            Map<String, String> asrData = transAsrWarmUps.stream().collect(Collectors.toMap(transAsrWarmUp -> transAsrWarmUp.getLangId().toString(), TransAsrWarmUp::getData));
            redisTemplate.opsForHash().putAll(RedisPrefixKey.warmUpDataMapKey(TranslationModeEnum.ASR), asrData);
        }
    }

    /**
     * 获取预热数据
     *
     * @param mode   服务类型
     * @param langId 语种id
     * @return
     */
    public String getData(TranslationModeEnum mode, Integer langId) {
        return Objects.requireNonNull(redisTemplate.opsForHash().get(RedisPrefixKey.warmUpDataMapKey(mode), langId.toString())).toString();
    }

    /**
     * 是否存在预热数据
     *
     * @param mode   服务类型
     * @param langId 语种id
     * @return
     */
    public Boolean exist(TranslationModeEnum mode, Integer langId) {
        return redisTemplate.opsForHash().hasKey(RedisPrefixKey.warmUpDataMapKey(mode), langId.toString());
    }
}
