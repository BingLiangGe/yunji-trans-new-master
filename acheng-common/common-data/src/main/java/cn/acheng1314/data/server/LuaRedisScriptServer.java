package cn.acheng1314.data.server;

import cn.acheng1314.im.entity.UserInfoModel;
import com.alibaba.fastjson.JSONObject;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.scripting.support.ResourceScriptSource;

import java.util.List;

@Configuration
public class LuaRedisScriptServer {

    @Bean
    public DefaultRedisScript<Long> zSetCountSource() {
        DefaultRedisScript<Long> redisScript = new DefaultRedisScript<>();
        redisScript.setResultType(Long.class);
        redisScript.setScriptSource(new ResourceScriptSource(new ClassPathResource("/lua/ZSetCountSource.lua")));
        return redisScript;
    }

    @Bean
    public DefaultRedisScript<Void> IncreaseScore() {
        DefaultRedisScript<Void> redisScript = new DefaultRedisScript<>();
        redisScript.setScriptSource(new ResourceScriptSource(new ClassPathResource("/lua/IncreaseScore.lua")));
        return redisScript;
    }

    @Bean
    public DefaultRedisScript<List<UserInfoModel>> ImUserOnlineStatusList() {
        DefaultRedisScript<List<UserInfoModel>> redisScript = new DefaultRedisScript<>();
        redisScript.setScriptSource(new ResourceScriptSource(new ClassPathResource("/lua/ImUserOnlineStatusList.lua")));
        return redisScript;
    }

    @Bean
    public DefaultRedisScript<JSONObject> WangYouConfig() {
        DefaultRedisScript<JSONObject> redisScript = new DefaultRedisScript<>();
        redisScript.setResultType(JSONObject.class);
        redisScript.setScriptSource(new ResourceScriptSource(new ClassPathResource("/lua/GetWangYouConfig.lua")));
        return redisScript;
    }

    @Bean
    public DefaultRedisScript<Void> RenewalWangYouConfig(){
        DefaultRedisScript<Void> redisScript = new DefaultRedisScript<>();
        redisScript.setScriptSource(new ResourceScriptSource(new ClassPathResource("/lua/RenewalWangYouConfig.lua")));
        return redisScript;
    }

    @Bean
    public DefaultRedisScript<Void> RecoverWangYouConfig(){
        DefaultRedisScript<Void> redisScript = new DefaultRedisScript<>();
        redisScript.setScriptSource(new ResourceScriptSource(new ClassPathResource("/lua/RecoverWangYouConfig.lua")));
        return redisScript;
    }
}
