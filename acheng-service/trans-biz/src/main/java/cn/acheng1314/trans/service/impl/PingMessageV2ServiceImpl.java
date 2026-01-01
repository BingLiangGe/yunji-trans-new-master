package cn.acheng1314.trans.service.impl;


import cn.acheng1314.netty.pojo.Session;
import cn.acheng1314.trans.dto.WsMessageBindDTO;
import cn.acheng1314.trans.dto.ws.BaseModel;
import cn.acheng1314.trans.websoket.v2.service.IMessageV2Service;
import com.alibaba.fastjson.JSONObject;
import org.springframework.stereotype.Service;

/**
 * ping消息处理器
 */
@Service
public class PingMessageV2ServiceImpl implements IMessageV2Service {
    @Override
    public void processMessage(Session session, BaseModel baseModel, WsMessageBindDTO bindDTO) {
        session.sendText(JSONObject.toJSONString(baseModel));
    }
}
