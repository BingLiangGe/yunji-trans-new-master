package com.yunji.ws.service.impl;

import acheng1314.cn.model.ResponseWrap;
import com.alibaba.fastjson.JSONObject;
import com.yunji.ws.dto.ControlDTO;
import com.yunji.ws.pojo.Session;
import com.yunji.ws.service.IMessageProcessService;
import com.yunji.ws.service.MessageProcessFactory;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

/**
 * 消息处理
 */
@Slf4j
@Service
public class MessageProcessServiceImpl implements IMessageProcessService {

    @Autowired
    private MessageProcessFactory messageProcessFactory;

    @Override
    public void processMessage(Session session, String message) {
        log.info("ws翻译 -> ws接到指令，开始处理：{}", message);
        long startTime = System.currentTimeMillis();
        //获取操作类型，并执行具体事务
        ControlDTO dto = JSONObject.parseObject(message, ControlDTO.class);
        //通过工厂模式获取对应的对象，并完成数据转换
        messageProcessFactory.getService(dto.getTopic()).processMessage(session, dto);

        log.info("ws翻译 -> ws收到结果，当前操作：{}，处理耗时：{}", dto.getTopic(), System.currentTimeMillis() - startTime);

    }

    @Override
    public void sendValidFailedMsg(Session session, String msg) {
        session.sendText(JSONObject.toJSONString(ResponseWrap<HttpStatus>().initHttpCode(HttpStatus.BAD_REQUEST, msg)));
    }
}
