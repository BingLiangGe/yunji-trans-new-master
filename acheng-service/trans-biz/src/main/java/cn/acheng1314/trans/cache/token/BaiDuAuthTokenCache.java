package cn.acheng1314.trans.cache.token;


import cn.acheng1314.baidu.BaiduServer;
import cn.acheng1314.trans.translation.common.constants.RedisPrefixKey;
import cn.acheng1314.trans.enums.TranslationModeEnum;
import cn.acheng1314.trans.enums.TranslatorNameEnum;
import cn.acheng1314.trans.translation.common.model.params.BaiDuParams;
import cn.acheng1314.trans.translation.common.model.params.ChannelParams;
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
public class BaiDuAuthTokenCache {

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Autowired
    private StringRedisTemplate stringRedisTemplate;


    /**
     * 百度获取token
     *
     * @param channelParams
     * @return
     */
    public String login(ChannelParams channelParams) {
        BaiDuParams params = (BaiDuParams) channelParams;
        String token = BaiduServer.token(params.getAuthHost(), params.getApiKey(), params.getSecurityKey());
        String cacheKey = RedisPrefixKey.channelTokens(TranslatorNameEnum.BAIDU, params.getApiKey() + params.getSecurityKey());
        if(StringUtils.isNotBlank(token)){
            stringRedisTemplate.opsForValue().set(cacheKey, token, 30 * 60L, TimeUnit.SECONDS);
            AuthTokenCache.tokenMap.put(cacheKey, token);
        }
        return token;
    }


    /**
     * 可能存在多个百度账号，因此需要每个账号都进行token刷新
     * 每30分钟需要重新登录
     */
    @Scheduled(cron = "0 0/30 * * * ?")
    public void baiduTokenRefresh() {
        List<Object> values = redisTemplate.opsForHash().values(RedisPrefixKey.channelAccountMapKey(TranslatorNameEnum.BAIDU, TranslationModeEnum.TTS));
        values.forEach(item -> login((BaiDuParams) item));
        log.info("[BAIDU] token刷新，读取到[BAIDU]的配置组：{}, 各项配置的token刷新成功", JSON.toJSONString(values));
    }

}
