package cn.acheng1314.admin.security.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationListener;
import org.springframework.security.web.session.HttpSessionDestroyedEvent;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import javax.servlet.http.HttpSession;
import java.util.concurrent.ConcurrentHashMap;

@Component
@Slf4j
public class SessionDestroyedEventListener implements ApplicationListener<HttpSessionDestroyedEvent> {

    @Resource(name = "onlineUser")
    private ConcurrentHashMap<String, HttpSession> onlineUser;

    @Override
    public void onApplicationEvent(HttpSessionDestroyedEvent event) {
        HttpSession session = event.getSession();
        String sessionId = session.getId();
        try {
            // 移除session
            onlineUser.remove(sessionId);
        } catch (Exception e) {
            log.error("移除session异常!", e);
        }
    }
}
