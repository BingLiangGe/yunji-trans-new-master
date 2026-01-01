package cn.acheng1314.trans.websoket.v1.impl.p2p;

import cn.acheng1314.device.feign.RemoteDeviceApi;
import cn.acheng1314.netty.pojo.Session;
import cn.acheng1314.trans.components.SessionComponent;
import cn.acheng1314.trans.dto.P2pAckDTO;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.Collection;

@Slf4j
@Service
public class P2pAckMessageImpl {

    @Autowired
    private SessionComponent sessionComponent;

    @Autowired
    private RemoteDeviceApi remoteDeviceApi;

    public void processMessage(Session session, P2pAckDTO message) {
        JSONObject dataJson = JSON.parseObject(message.getData());
        String receiver=null;
        if(StringUtils.isNotBlank(message.getReceiver())){
            receiver=message.getReceiver();
        }
        if(StringUtils.isBlank(message.getReceiver()) && StringUtils.isNotBlank(dataJson.getString("receiver"))){
            receiver= dataJson.getString("receiver");
        }
        if(StringUtils.isBlank(receiver)){
            return;
        }
        String action = dataJson.getString("action");
        if(log.isDebugEnabled()) {
            log.debug("{} , ACK 消息确认：{}", action, message);
        }
        Collection<Session> sessionList = sessionComponent.getSessionList(receiver);
        sessionList.parallelStream().forEach(session1 -> {
            if (null != session1 && session1.isActive()) {
                session1.sendText(JSONObject.toJSONString(message));
//                message.setCode(HttpStatus.OK.value());
//                message.setMethod("response");
//                session.sendText(JSONObject.toJSONString(message));
            } else {
                message.setCode(HttpStatus.NOT_FOUND.value());
                message.setMethod("response");
                session.sendText(JSONObject.toJSONString(message));

            }

        });
    }


}
