package cn.acheng1314.trans.im;

import cn.acheng1314.netty.pojo.Session;
import cn.acheng1314.trans.components.SessionComponent;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Collection;

@Component
public class ImSender {

    @Autowired
    private SessionComponent sessionComponent;


    /**
     * 只推送给clientType客户端
     *
     * @param userId     账号
     * @param clientType 客户端类型
     * @param message    推送的消息
     * @return
     */
    public void send(String userId, String clientType, String message) {
        Session session = sessionComponent.getSession(sessionComponent.getDeviceTagByUserId(userId), clientType);
        if (session == null) return;
        if (session.isActive()) session.sendText(message);
    }

    /**
     * 消息发送给所有客户端
     *
     * @param userId  用户id
     * @param message 推送的消息
     * @return
     */
    public void send(String userId, String message) {
        Collection<Session> onlineClients = sessionComponent.getSessionList(sessionComponent.getDeviceTagByUserId(userId));
        if (onlineClients == null) return;
        for (Session session : onlineClients) if (session.isActive()) session.sendText(message);
    }

    /**
     * 推送给除clientType客户端外的其他客户端
     *
     * @param userId     用户id
     * @param clientType 排除推送的客户端类型
     * @param message    消息
     * @return
     */
    public void excludeClientTypeSend(String userId, String clientType, String message) {
        Collection<Session> onlineClients = sessionComponent.getSessionList(sessionComponent.getDeviceTagByUserId(userId), clientType);
        if (onlineClients == null) return;
        for (Session session : onlineClients) if (session.isActive()) session.sendText(message);
    }

}
