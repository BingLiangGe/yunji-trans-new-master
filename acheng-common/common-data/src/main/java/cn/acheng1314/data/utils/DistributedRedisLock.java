package cn.acheng1314.data.utils;

import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.redisson.Redisson;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.redisson.config.Config;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.data.redis.RedisProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.util.ReflectionUtils;

import java.lang.reflect.Method;
import java.util.concurrent.TimeUnit;

/**
 * @author cheng
 */
@Configuration
@Slf4j
@EnableConfigurationProperties({RedisProperties.class})
public class DistributedRedisLock {

    @Autowired
    private RedissonClient redissonClient;

    //从配置类中获取redisson对象
    private final String LOCK_TITLE = "redisLock_";

//    //加锁
//    public boolean acquire(String lockName) {
//        //声明key对象
//        String key = LOCK_TITLE + lockName;
//        //获取锁对象
//        RLock mylock = redissonClient.getLock(key);
//        //加锁，并且设置锁过期时间，防止死锁的产生
//        mylock.lock(5, TimeUnit.MINUTES);
//        log.info("======lock======" + Thread.currentThread().getName());
//        //加锁成功
//        return true;
//    }

    /**
     * 开始尝试加锁，加锁成功返回成功，否则失败！获取锁做多等待8秒，锁定最长时间两分钟
     *
     * @param preName  锁前缀
     * @param lockName 锁名称
     * @return
     */
    public boolean acquire( String lockName) {
        return acquire(lockName, 8, 2 * 60);
    }

    /**
     * 开始尝试加锁，加锁成功返回成功，否则失败！
     *
     * @param preName     锁前缀
     * @param lockName    锁名称
     * @param waitSeconds 等待时间
     * @param lockSeconds 锁定时间
     * @return
     */
    public boolean acquire(String lockName, Integer waitSeconds, Integer lockSeconds) {
        //声明key对象
        String key =  LOCK_TITLE + lockName;
        //获取锁对象
        RLock mylock = redissonClient.getLock(key);
        try {
            //尝试加锁，并且设置锁过期时间，防止死锁的产生
            boolean lock = mylock.tryLock(waitSeconds, lockSeconds, TimeUnit.SECONDS);
            log.info("======lock_{}======thread:{}========name:{}========", lock, Thread.currentThread().getName(), key);
            //加锁成功
            return lock;
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        return Boolean.FALSE;
    }

    //锁的释放
    public void release(String lockName) {
        //必须是和加锁时的同一个key
        String key = LOCK_TITLE + lockName;
        //获取所对象
        RLock mylock = redissonClient.getLock(key);
        //释放锁（解锁）
        mylock.unlock();
        log.info("======unlock======" + Thread.currentThread().getName());
    }
}
