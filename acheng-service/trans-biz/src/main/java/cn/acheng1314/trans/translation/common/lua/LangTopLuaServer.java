package cn.acheng1314.trans.translation.common.lua;

import cn.acheng1314.trans.enums.ActionEnum;
import cn.acheng1314.trans.enums.WebSocketServerEnum;
import cn.acheng1314.trans.translation.common.constants.RedisPrefixKey;
import com.alibaba.fastjson.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.scripting.support.ResourceScriptSource;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.util.ArrayList;
import java.util.List;

@Service
public class LangTopLuaServer {

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    private final DefaultRedisScript<Object> getRedisScript = new DefaultRedisScript<>();

    public LangTopLuaServer() {
        super();
    }

    @PostConstruct
    public void init() {
        /**
         * 启动加载lua脚本
         */
        getRedisScript.setResultType(Object.class);
        getRedisScript.setScriptSource(new ResourceScriptSource(new ClassPathResource("/lua/LangTopAddOrUpdate.lua")));
    }

    public void addOrUpdate(WebSocketServerEnum actionEnum, String country, String province, String lang){
        List<String> params = new ArrayList<>();
        params.add(RedisPrefixKey.langTopTypeKey(actionEnum, country));
        params.add(province);
        params.add(lang);
        params.add(RedisPrefixKey.langTopCountryKey(actionEnum));
        JSONObject object = new JSONObject();
        object.put("country", country);
        object.put("lang", lang);
        params.add(object.toString());
        redisTemplate.execute(getRedisScript, params);
    }


}
