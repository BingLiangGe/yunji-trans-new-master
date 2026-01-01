package cn.acheng1314.trans.cache.listener;

import cn.acheng1314.trans.cache.listener.base.ListenPrefix;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * @Title: 使用redis有效期计时, 失效通知禁用服务源
 * @Author: X-TAN
 * @Date: 2020/5/13 20:10
 */
@Slf4j
@Component
public class ExpiredListener {

    /**
     * 失效通知事件
     * @param key
     */
    @ListenPrefix("test")
    public void message(String key) {
        log.info("key失效 -> {}", key);
    }
}

