package cn.acheng1314.trans.cache.listener;

import cn.acheng1314.trans.service.ITransPropertyService;
import cn.acheng1314.trans.cache.listener.base.ListenPrefix;
import cn.acheng1314.trans.translation.common.constants.RedisPackagePrefixKey;
import cn.acheng1314.trans.entity.TransProperty;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * @Title: 使用redis有效期计时, 失效通知禁用服务源
 * @Author: X-TAN
 * @Date: 2020/5/13 20:10
 */
@Slf4j
@Component
public class PropertyExpiredListener {
    @Autowired
    private ITransPropertyService transPropertyService;

    @Autowired
    private StringRedisTemplate redisTemplate;

    /**
     * 使用redis有效期计时
     *
     * @param model
     */
    public void expire(TransProperty model) {
        //获取过期时间
        LocalDateTime localDateTime = model.getExpiredTime().atTime(0, 0, 0);
        long expired = localDateTime.toInstant(ZoneOffset.of("+8")).toEpochMilli();

        //当前时间
        long now = System.currentTimeMillis();

        //使用redis有效期计时
        redisTemplate.opsForValue().set(
                RedisPackagePrefixKey.PROPERTY_EXPIRED.concat(model.getId().toString()),
                "",
                expired - now,
                TimeUnit.MILLISECONDS);
    }

    /**
     * 项目加载时，刷新有效期倒计时，避免功能失效的补救措施
     */
    public void init() {
        List<TransProperty> transProperties = transPropertyService.queryNotExpiredList();
        transProperties.forEach(this::expire);
    }

    /**
     * 失效通知事件
     * 当前失效只有一个项目，多项目需要添加锁，确保只处理一次。避免不必要的资源开销
     *
     * @param key
     */
    @ListenPrefix(RedisPackagePrefixKey.PROPERTY_EXPIRED)
    public void message(String key) {
        String id = key.replace(RedisPackagePrefixKey.PROPERTY_EXPIRED, "");
        log.info("服务源配置失效 -> 配置id ：{}", id);
        TransProperty model = transPropertyService.selectById(Integer.parseInt(id));
        model.setStatus(Boolean.FALSE);
        //失效修改状态，清除缓存
        transPropertyService.update(model);
    }
}

