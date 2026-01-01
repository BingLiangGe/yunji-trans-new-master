package cn.acheng1314.admin.security.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationListener;
import org.springframework.security.web.session.HttpSessionCreatedEvent;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import javax.servlet.http.HttpSession;
import java.util.concurrent.ConcurrentHashMap;

@Component
@Slf4j
public class SessionCreatedEventListener implements ApplicationListener<HttpSessionCreatedEvent> {

    @Resource(name = "onlineUser")
    private ConcurrentHashMap<String, HttpSession> onlineUser;

    @Override
    public void onApplicationEvent(HttpSessionCreatedEvent event) {
        HttpSession session = event.getSession();
        String sessionId = session.getId();
        try {
            // 保存 session
            onlineUser.put(sessionId, session);
        } catch (Exception e) {
            log.info("添加session异常!", e);
        }
    }
}
