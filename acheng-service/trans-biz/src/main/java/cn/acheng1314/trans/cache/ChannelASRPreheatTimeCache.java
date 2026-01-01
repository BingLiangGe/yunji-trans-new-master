package cn.acheng1314.trans.cache;

import cn.acheng1314.trans.entity.TransChannel;
import cn.acheng1314.trans.mapper.TransChannelMapper;
import cn.acheng1314.trans.translation.common.constants.RedisPrefixKey;
import cn.acheng1314.trans.enums.TranslationModeEnum;
import cn.acheng1314.trans.enums.TranslatorNameEnum;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisCallback;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @Title: 渠道ASR服务预热时间缓存
 * @Author: X-TAN
 * @Date: 2020/5/15 16:37
 */
@Slf4j
@Component
public class ChannelASRPreheatTimeCache {

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Autowired
    private TransChannelMapper transChannelMapper;

    //启动时加载渠道ASR服务预热时间
    public void init() {
        List<TransChannel> transChannels = transChannelMapper.selectList(Wrappers.<TransChannel>lambdaQuery().gt(TransChannel::getAsrPreheatTime, 0));
        Map<String, Integer> map = transChannels.stream().collect(Collectors.toMap(TransChannel::getChannelCode, TransChannel::getAsrPreheatTime));
        redisTemplate.delete(RedisPrefixKey.preheatTimeMapKey(TranslationModeEnum.ASR));
        redisTemplate.opsForHash().putAll(RedisPrefixKey.preheatTimeMapKey(TranslationModeEnum.ASR), map);
    }

    /**
     * 获取预热时限
     *
     * @param translatorName 服务源枚举值
     * @return
     */
    public Integer getPreheatTime(TranslatorNameEnum translatorName, TranslationModeEnum mode) {
        String mapKey = RedisPrefixKey.preheatTimeMapKey(mode);
        Object preheatTime = redisTemplate.opsForHash().get(mapKey, translatorName.name());
        log.info("【ASR】预热时效查询 ->【RK】：{}, 【MK】：{}, 【MV】：{}", mapKey, translatorName.name(), preheatTime);
        return Integer.parseInt(Objects.requireNonNull(preheatTime).toString());
    }

    /**
     * 修改预热时限
     *
     * @param translatorName 服务源枚举值
     * @param mode           服务类型
     * @param time           到期时间
     */
    public void updatePreheatTime(TranslatorNameEnum translatorName, TranslationModeEnum mode, Integer time) {
        if (time > 0) {
            redisTemplate.opsForHash().delete(RedisPrefixKey.preheatTimeMapKey(mode), translatorName.name());
            redisTemplate.opsForHash().put(RedisPrefixKey.preheatTimeMapKey(mode), translatorName.name(), time);
        }
    }

    /**
     * 已经存在不做预热处理，不存在则预热指定渠道
     *
     * @param translatorName   服务源枚举值
     * @param mode             服务类型
     * @param sourceLanguageId 源语种id
     * @return
     */
    public Boolean setNxAndExpire(TranslatorNameEnum translatorName, TranslationModeEnum mode, Integer sourceLanguageId) {
        //获取预热时限（分钟）
        Integer minute = getPreheatTime(translatorName, mode);
        String key = RedisPrefixKey.isPreheatedKey(translatorName, mode, sourceLanguageId);
        return redisTemplate.execute((RedisCallback<Boolean>) connection -> {
            byte[] bytes = key.getBytes();
            Boolean setNX = connection.setNX(bytes, "".getBytes());
            //如果预热时效有中断过，是重新调用的异步预热，则延长预热时间
            if (Boolean.TRUE.equals(setNX)) {
                connection.expire(bytes, minute * 60L);
            }
            return setNX;
        });
    }

    /**
     * 如果已经存在预热，预热结束之前如果存在预热蓄时操作。则调用该接口
     *
     * @param translatorName   服务源枚举值
     * @param mode             服务类型
     * @param sourceLanguageId 源语种id
     */
    @Async
    public void expire(TranslatorNameEnum translatorName, TranslationModeEnum mode, Integer sourceLanguageId) {
        //获取预热时限（分钟）
        Integer minute = getPreheatTime(translatorName, mode);
        String key = RedisPrefixKey.isPreheatedKey(translatorName, mode, sourceLanguageId);
        redisTemplate.execute((RedisCallback<Boolean>) connection -> {
            byte[] bytes = key.getBytes();
            //延长时间预热时间
            return connection.expire(bytes, minute * 60L);
        });
    }
}
