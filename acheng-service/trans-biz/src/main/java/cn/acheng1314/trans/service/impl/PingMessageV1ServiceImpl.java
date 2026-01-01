package cn.acheng1314.trans.service.impl;


import cn.acheng1314.netty.pojo.Session;
import cn.acheng1314.trans.dto.ControlDTO;
import cn.acheng1314.trans.dto.StringMsgDTO;
import cn.acheng1314.trans.dto.WsMessageBindDTO;
import cn.acheng1314.trans.websoket.v1.IMessageV1Service;
import com.alibaba.fastjson.JSONObject;
import org.springframework.stereotype.Service;

/**
 * ping消息处理器
 */
@Service
public class PingMessageV1ServiceImpl implements IMessageV1Service {
    @Override
    public void processMessage(Session session, ControlDTO dto, WsMessageBindDTO bindDTO) {
        dto.setData(new StringMsgDTO());
        dto.setMethod(method);
        session.sendText(JSONObject.toJSONString(dto));
    }
}
