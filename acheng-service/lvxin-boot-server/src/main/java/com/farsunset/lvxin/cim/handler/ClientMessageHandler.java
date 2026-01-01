package com.farsunset.lvxin.cim.handler;

import com.alibaba.fastjson.JSONObject;
import com.farsunset.cim.sdk.server.handler.CIMRequestHandler;
import com.farsunset.cim.sdk.server.model.CIMSession;
import com.farsunset.cim.sdk.server.model.ReplyBody;
import com.farsunset.cim.sdk.server.model.SentBody;
import com.farsunset.lvxin.cim.push.MessagePusherProxy;
import com.farsunset.lvxin.model.Message;
import com.farsunset.lvxin.service.CIMSessionService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Set;

@Component
public class ClientMessageHandler implements CIMRequestHandler {

    @Resource
    private MessagePusherProxy messagePusherProxy;

    @Resource
    private CIMSessionService cimSessionService;

    @Override
    public void process(CIMSession session, SentBody body) {
        ReplyBody reply = new ReplyBody();
        reply.setKey(body.getKey());
        reply.setCode(HttpStatus.OK.value());
        reply.setTimestamp(System.currentTimeMillis());

        session.write(reply);

        //分发消息
        Set<String> keySet = body.getKeySet();
        JSONObject jb = new JSONObject();
        for (String s : keySet) {
            jb.put(s, body.get(s));
        }

        Message message = JSONObject.parseObject(jb.toString(), Message.class);

        messagePusherProxy.push(message);
    }
}
