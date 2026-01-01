package cn.acheng1314.admin.security.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationListener;
import org.springframework.security.web.authentication.session.SessionFixationProtectionEvent;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import javax.servlet.http.HttpSession;
import java.util.concurrent.ConcurrentHashMap;

@Component
@Slf4j
public class SessionFixationProtectionEventListener implements ApplicationListener<SessionFixationProtectionEvent> {

    @Resource(name = "onlineUser")
    private ConcurrentHashMap<String, HttpSession> onlineUser;

    @Override
    public void onApplicationEvent(SessionFixationProtectionEvent event) {
        String oldSessionId = event.getOldSessionId();
        String newSessionId = event.getNewSessionId();
        try {
            onlineUser.put(newSessionId, onlineUser.remove(oldSessionId));
        } catch (Exception e) {
            log.error("更换sessionId异常!", e);
        }
    }

}
