package cn.acheng1314.trans.websoket.v1.impl.p2p;

import cn.acheng1314.netty.pojo.Session;
import cn.acheng1314.trans.components.SessionComponent;
import cn.acheng1314.trans.dto.ControlDTO;
import cn.acheng1314.trans.dto.WsMessageBindDTO;
import cn.acheng1314.trans.websoket.v1.IMessageV1Service;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.Collection;

@Slf4j
@Service
public class P2pMessageImpl implements IMessageV1Service {

    @Autowired
    private SessionComponent sessionComponent;

    @Override
    public void processMessage(Session session, ControlDTO message, WsMessageBindDTO bindDTO) {
        if (StringUtils.isBlank(message.getReceiver())) {
            return;
        }
        if(log.isDebugEnabled()) {
            log.debug("设备 p2p 消息：{}", message);
        }
        Collection<Session> sessionList = sessionComponent.getSessionList(message.getReceiver());
        sessionList.parallelStream().forEach(session1 ->{
            if (null != session1 && session1.isActive()) {
                if(log.isDebugEnabled()) {
                    log.debug("接收方：{}, session状态在线. 开始转发 p2p 消息, seq：{}", message.getReceiver(), message.getSeq());
                }
                session1.sendText(JSONObject.toJSONString(message));
//                message.setCode(HttpStatus.OK.value());
//                message.setMethod("response");
//                session.sendText(JSONObject.toJSONString(message));
            } else {
                if(log.isDebugEnabled()) {
                    log.info("接收方：{}, session状态离线. 不转发 p2p 消息, seq：{}", message.getReceiver(), message.getSeq());
                }
                message.setCode(HttpStatus.NOT_FOUND.value());
                message.setMethod("response");
                session.sendText(JSONObject.toJSONString(message));
            }
        });
    }
}
