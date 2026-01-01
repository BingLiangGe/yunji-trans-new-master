package cn.acheng1314.data.utils;

import acheng1314.cn.exceptions.BusinessException;
import cn.acheng1314.device.entity.DeviceWangYouConfig;
import cn.acheng1314.device.vo.DeviceWangYouConfigVO;
import com.alibaba.fastjson.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class LuaUtil {

    @Autowired
    private DefaultRedisScript<Long> zSetCountSource;

    @Qualifier("IncreaseScore")
    @Autowired
    private DefaultRedisScript<Void> increaseScore;

    @Autowired
    private DefaultRedisScript<JSONObject> wangYouConfig;

    @Qualifier("RenewalWangYouConfig")
    @Autowired
    private DefaultRedisScript<Void> renewalWangYouConfig;

    @Autowired
    @Qualifier("RecoverWangYouConfig")
    private DefaultRedisScript<Void> recoverWangYouConfig;

    @Autowired
    private final RedisTemplate<String, Object> redisTemplate;

    public LuaUtil(RedisTemplate<String, Object> redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    /**
     * 获取key，value的score总值
     */
    public Long countScore(String key) {
        ArrayList<String> keys = new ArrayList<>();
        keys.add(key);
        return redisTemplate.execute(zSetCountSource, keys);
    }

    /**
     * 增加分数
     * @param key
     * @param score
     */
    public void increaseScore(String key, Long score){
        List<String> keys = new ArrayList<>();
        keys.add(key);
        keys.add(score.toString());
        redisTemplate.execute(increaseScore, keys);
    }

    /**
     * 获取网优配置信息
     * 从初始池中取出并存入已使用池，在适用池中添加当前时间用来做过期判断
     * @return
     */
    public DeviceWangYouConfig getWangYouConfig(String configKey, String usedKey, String exKey){
        List<String> keys = new ArrayList<>();
        keys.add(configKey);
        keys.add(usedKey);
        keys.add(exKey);
        JSONObject execute = redisTemplate.execute(wangYouConfig, keys, System.currentTimeMillis());
        if (execute == null) throw new BusinessException("网优token认证参数池告罄，请补充！");
        return JSONObject.parseObject(execute.toJSONString(), DeviceWangYouConfig.class);
    }

    public void renewalWangYouConfig(String exKey, List<String> imeis){
        List<String> keys = new ArrayList<>();
        keys.add(exKey);
        keys.add(JSONObject.toJSONString(imeis));
        redisTemplate.execute(renewalWangYouConfig, keys, System.currentTimeMillis());
    }

    public void recoverWangYouConfig(String configKey, String usedConfigKey, String exKey, List<String> imeis){
        List<String> keys = new ArrayList<>();
        keys.add(configKey);
        keys.add(usedConfigKey);
        keys.add(exKey);
        keys.add(JSONObject.toJSONString(imeis));
        redisTemplate.execute(recoverWangYouConfig, keys);
    }
}
