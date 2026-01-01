package cn.acheng1314.device.cache;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.event.ApplicationStartedEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.context.annotation.Configuration;

@Slf4j
@Configuration
public class ProjectCache implements ApplicationListener<ApplicationStartedEvent> {

    @Autowired
    private WangYouConfigCache wangYouConfigCache;

    @Override
    public void onApplicationEvent(ApplicationStartedEvent event) {
        wangYouConfigCache.initConfig();
    }
}
