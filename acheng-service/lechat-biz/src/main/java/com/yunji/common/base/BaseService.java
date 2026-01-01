package com.yunji.common.base;


import java.util.concurrent.TimeUnit;


import javax.servlet.http.HttpServletRequest;


import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

@Component
public class BaseService {
    public String defaultHeaderImage = "http://cdn.yunjivip.cn/image/4.png";

    public Logger logger = LoggerFactory.getLogger(getClass());

    @Autowired
    public RedisTemplate redisTemplate;

    public void setValue(String key, Object obj, Integer expire, TimeUnit timeUnit) {
        redisTemplate.opsForValue().set(key, obj, expire, timeUnit);
    }

    public void setValue(String key, Object obj) {
        redisTemplate.opsForValue().set(key, obj);

    }

    public Object getValue(String key) {
        return redisTemplate.opsForValue().get(key);
    }

    public boolean deleteKey(String key) {
        return redisTemplate.delete(key);
    }

    public String getClientIP(HttpServletRequest request) {
        String fromSource = "X-Real-IP";
        String ip = request.getHeader("X-Real-IP");
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("X-Forwarded-For");
            fromSource = "X-Forwarded-For";
        }
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
            fromSource = "Proxy-Client-IP";
        }
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
            fromSource = "WL-Proxy-Client-IP";
        }
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
            fromSource = "request.getRemoteAddr";
        }

        return ip;
    }

}
