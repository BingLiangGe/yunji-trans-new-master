package cn.acheng1314.trans.cache.token;


import acheng1314.cn.exceptions.BusinessException;
import cn.acheng1314.alefen.AleFenServer;
import cn.acheng1314.trans.translation.common.constants.RedisPrefixKey;
import cn.acheng1314.trans.enums.TranslationModeEnum;
import cn.acheng1314.trans.enums.TranslatorNameEnum;
import cn.acheng1314.trans.translation.common.model.params.AleFenParams;
import cn.acheng1314.trans.translation.common.model.params.ChannelParams;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.Base64;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * @Title: AleFen-token刷新类
 * @Author: X-TAN
 * @Date: 2020/4/15 17:48
 */
@Slf4j
@Service
public class AleFenAuthTokenCache {

    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;


    public String login(ChannelParams channelParams) {
        AleFenParams aleFenParams = (AleFenParams) channelParams;
        String accessToken = getAccessToken(aleFenParams);
        String cacheKey = RedisPrefixKey.channelTokens(TranslatorNameEnum.ALEFEN, aleFenParams.getUserName() + aleFenParams.getPassword());
        if(StringUtils.isNotBlank(accessToken)){
            stringRedisTemplate.opsForValue().set(cacheKey, accessToken, 30 * 60L, TimeUnit.SECONDS);
            AuthTokenCache.tokenMap.put(cacheKey, accessToken);
        }
        return accessToken;
    }

    /**
     * 可能存在多个ALEFEN账号，因此需要每个账号都进行token刷新
     * 每30分钟需要重新登录
     */
    @Scheduled(cron = "0 0/30 * * * ?")
    public void aleFenTokenRefresh() {
        List<Object> values = redisTemplate.opsForHash().values(RedisPrefixKey.channelAccountMapKey(TranslatorNameEnum.ALEFEN, TranslationModeEnum.TT));
        values.forEach(item -> login((AleFenParams) item));
        log.info("[ALEFEN] token刷新，读取到[ALEFEN]的配置组：{}, 各项配置的token刷新成功", JSON.toJSONString(values));
    }


    /**
     * 获取登录token
     */
    private String getAccessToken(AleFenParams aleFenParams) {
        //AleFen登录获取token,用户名与密码进行base64编码
        String basic64 = aleFenParams.getUserName().concat(":").concat(aleFenParams.getPassword());
        String authorization = "Basic " + Base64.getEncoder().encodeToString(basic64.getBytes());
        String result = AleFenServer.login(authorization, aleFenParams.getHost());
        if (StringUtils.isEmpty(result))
            throw new BusinessException("【ALEFEN】登录失败，返回为空：，所用登录配置参数：".concat(JSON.toJSONString(aleFenParams)));
        JSONObject jsonObject = JSONObject.parseObject(result);
        //message为返回的错误信息{message:{}}
        String message = jsonObject.getString("message");
        if (StringUtils.isNotBlank(message)) throw new BusinessException("【ALEFEN】".concat(message));
        //得到返回token
        String accessToken = jsonObject.getString("access_token");
        if (StringUtils.isEmpty(accessToken)) throw new BusinessException("【ALEFEN】无法获取到登录token");
        return accessToken;
    }
}
