package cn.acheng1314.trans.translation.common.lua;

import cn.acheng1314.trans.enums.ActionEnum;
import cn.acheng1314.trans.enums.WebSocketServerEnum;
import cn.acheng1314.trans.translation.common.constants.RedisPrefixKey;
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
 * 市级语言排行榜
 */
@Service
public class CityLangTopLuaServer {

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    private final DefaultRedisScript<Object> getRedisScript = new DefaultRedisScript<>();

    public CityLangTopLuaServer() {
        super();
    }

    @PostConstruct
    public void init() {
        /**
         * 启动加载lua脚本
         */
        getRedisScript.setResultType(Object.class);
        getRedisScript.setScriptSource(new ResourceScriptSource(new ClassPathResource("/lua/CityLangTopAddOrUpdate.lua")));
    }

    public void addOrUpdate(WebSocketServerEnum actionEnum, String country, String cityId, String lang){
        List<String> params = new ArrayList<>();
        params.add(RedisPrefixKey.cityLangTopTypeKey(actionEnum, country));
        params.add(cityId);
        params.add(lang);
        redisTemplate.execute(getRedisScript, params);
    }


}
