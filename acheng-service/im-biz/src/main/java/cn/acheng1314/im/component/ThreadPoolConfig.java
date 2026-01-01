package cn.acheng1314.im.component;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.Executor;
import java.util.concurrent.SynchronousQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

/**
 * 线程池配置类
 */
@Configuration
public class ThreadPoolConfig {

    @Bean
    public Executor taskExecutor() {
        return new ThreadPoolExecutor(50,
                100,
                10,
                TimeUnit.SECONDS,
                new SynchronousQueue<>());
    }

}
