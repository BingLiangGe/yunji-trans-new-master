package cn.acheng1314.trans.components;

import cn.acheng1314.opus.OpusService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.DependsOn;

import java.util.concurrent.Executor;
import java.util.concurrent.SynchronousQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

@Configuration
@DependsOn(value = "yunjiProperty")
public class TransConfiguration {

    @Autowired
    private YunjiProperty yunjiProperty;

    @Bean
    public Executor myExecutors() {
        return new ThreadPoolExecutor(yunjiProperty.getCorePoolSize(),
                yunjiProperty.getMaximumPoolSize(),
                yunjiProperty.getKeepAliveTime(),
                TimeUnit.SECONDS,
                new SynchronousQueue<>());
    }

    @Bean(initMethod = "init", destroyMethod = "destroy")
    public OpusService opusService() {
        return new OpusService();
    }

}
