package cn.acheng1314.push.google.compnent;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

@Slf4j
@Component
public class BatchPushConsumer{

    private final ScheduledExecutorService executorService = Executors.newSingleThreadScheduledExecutor();

    private final AtomicBoolean isRun = new AtomicBoolean(false);

    public void run(Runnable runnable, int delay, TimeUnit timeUnit){
        if (isRun.get()){
            return;
        }
        isRun.set(true);
        executorService.schedule(runnable, delay, timeUnit);
    }

    public void shutdown(){
        executorService.shutdown();
    }


}
