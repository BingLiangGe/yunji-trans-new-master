package cn.acheng1314.push.component;

import cn.acheng1314.push.google.GooglePushServer;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.event.ApplicationStartedEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.context.annotation.Configuration;

@Slf4j
@Configuration
public class ProjectInitComponent implements ApplicationListener<ApplicationStartedEvent> {


    @Override
    public void onApplicationEvent(ApplicationStartedEvent event) {
        //加载谷歌认证信息
//        GooglePushServer.initFirebaseAuth();
        log.info("-----------GooglePush加载完毕----------");
    }
}
