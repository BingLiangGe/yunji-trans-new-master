package com.yunji.ws.service.impl;


import com.alibaba.fastjson.JSONObject;
import com.yunji.ws.dto.ControlDTO;
import com.yunji.ws.pojo.Session;
import com.yunji.ws.service.IMessageService;
import org.springframework.stereotype.Service;

/**
 * ping消息处理器
 */
@Service
public class PingMessageServiceImpl implements IMessageService {
    @Override
    public void processMessage(Session session, ControlDTO dto) {
        dto.setMethod(method);
        session.sendText(JSONObject.toJSONString(dto));
    }
}
