package cn.acheng1314.trans.translation.common.lua;

import cn.acheng1314.trans.translation.common.model.params.ChannelParams;
import cn.acheng1314.trans.translation.common.constants.RedisPrefixKey;
import cn.acheng1314.trans.enums.TranslationModeEnum;
import cn.acheng1314.trans.enums.TranslatorNameEnum;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.scripting.support.ResourceScriptSource;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.util.ArrayList;
import java.util.List;

/**
 * @Title: 获取渠道配置lua脚本调用执行类
 * @see: resources/lua/ChannelRequestLimit.lua
 * @Author: X-TAN
 * @Date: 2020/4/9 16:07
 */
@Service
public class QueryChannelParamsLuaServer {

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    private final DefaultRedisScript<ChannelParams> getRedisScript = new DefaultRedisScript<>();

    @PostConstruct
    public void init() {
        /**
         * 启动加载lua脚本
         */
        getRedisScript.setResultType(ChannelParams.class);
        getRedisScript.setScriptSource(new ResourceScriptSource(new ClassPathResource("/lua/ChannelRequestLimit.lua")));
    }

    /**
     * 获取渠道配置
     *
     * @param name  渠道名
     * @param mode  服务名
     * @param limit 最大限流值
     * @return
     */
    public ChannelParams getChannelParams(TranslatorNameEnum name, TranslationModeEnum mode, int limit) {
        /**
         * List设置Lua的KEYS
         */
        List<String> keyList = new ArrayList<>();
        keyList.add(RedisPrefixKey.channelAccountMapKey(name, mode));
        keyList.add(RedisPrefixKey.channelAccountLimitNumMapKey(name, mode));

        /**
         * 调用脚本并执行
         */
        return redisTemplate.execute(getRedisScript, keyList, limit);
    }
}
