package cn.acheng1314.trans.cache.token;


import cn.acheng1314.trans.translation.common.model.params.ChannelParams;
import cn.acheng1314.trans.translation.common.model.params.MicrosoftParams;
import cn.acheng1314.microsoft.MicrosoftServer;
import cn.acheng1314.trans.translation.common.constants.RedisPrefixKey;
import cn.acheng1314.trans.enums.TranslationModeEnum;
import cn.acheng1314.trans.enums.TranslatorNameEnum;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * @Title: Microsoft-token刷新类
 * @Author: X-TAN
 * @Date: 2020/4/15 17:48
 */
@Slf4j
@Service
public class MicrosoftAuthTokenCache {

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Autowired
    private StringRedisTemplate stringRedisTemplate;


    /**
     * 微软获取token
     *
     * @param channelParams
     * @return
     */
    public String login(ChannelParams channelParams) {
        MicrosoftParams params = (MicrosoftParams) channelParams;
        String token = MicrosoftServer.accessToken(params.getAuthHost(), params.getSpeechSubscriptionKey());
        String cacheKey = RedisPrefixKey.channelTokens(TranslatorNameEnum.MICROSOFT, params.getSpeechSubscriptionKey());
        if(StringUtils.isNotBlank(token)){
            stringRedisTemplate.opsForValue().set(cacheKey, token, 9 * 60L, TimeUnit.SECONDS);
            AuthTokenCache.tokenMap.put(cacheKey, token);
        }
        return token;
    }


    /**
     * 可能存在多个微软账号，因此需要每个账号都进行token刷新
     * 每9分钟需要重新登录
     */
    @Scheduled(cron = "0 0/9 * * * ?")
    public void microsoftTokenRefresh() {
        List<Object> values = redisTemplate.opsForHash().values(RedisPrefixKey.channelAccountMapKey(TranslatorNameEnum.MICROSOFT, TranslationModeEnum.TTS));
        values.forEach(item -> login((MicrosoftParams) item));
        log.info("[MICROSOFT] token刷新，读取到[MICROSOFT]的配置组：{}, 各项配置的token刷新成功", JSON.toJSONString(values));
    }

}
