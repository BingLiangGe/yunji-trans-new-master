package cn.acheng1314.trans.service.impl;

import acheng1314.cn.exceptions.BusinessException;
import cn.acheng1314.netty.pojo.Session;
import cn.acheng1314.trans.dto.WsMessageBindDTO;
import cn.acheng1314.trans.dto.ws.v5.BaseControlDTO;
import cn.acheng1314.trans.enums.ActionEnum;
import cn.acheng1314.trans.service.IMessageProcessV5Service;
import cn.acheng1314.trans.websoket.v5.service.MessageProcessFactoryV5;
import cn.acheng1314.trans.websoket.direct.impl.WyTSServiceImpl;
import cn.acheng1314.trans.websoket.direct.impl.WyTTSServiceImpl;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

/**
 * 消息处理
 */
@Slf4j
@Service
public class MessageProcessV5ServiceImpl implements IMessageProcessV5Service {

    @Autowired
    private MessageProcessFactoryV5 messageProcessFactoryV5;

    @Autowired
    private WyTTSServiceImpl wyTTSService;

    @Autowired
    private WyTSServiceImpl wyTSService;


    @Override
    public void processMessage(Session session, String message, WsMessageBindDTO bindDTO) {
        BaseControlDTO dto = JSON.parseObject(message, BaseControlDTO.class);
        try {
            String wyToken = session.getAttribute("wyToken");
            if (StringUtils.isNotBlank(wyToken)) {
                if (ActionEnum.tts.name().equalsIgnoreCase(dto.getAction()))
                    wyTTSService.tts(session, message, wyToken);
                if (ActionEnum.ts.name().equalsIgnoreCase(dto.getAction())) wyTSService.ts(session, message);
                return;
            }
            messageProcessFactoryV5.getService(dto.getAction()).processMessage(session, message, bindDTO);
        } catch (BusinessException e) {
            log.error("发生业务异常", e);
            sendExceptionMsg(session, dto, HttpStatus.METHOD_NOT_ALLOWED);
        } catch (Exception e) {
            log.error("发生系统异常", e);
            sendExceptionMsg(session, dto, HttpStatus.INTERNAL_SERVER_ERROR);
        }

    }

    public void sendExceptionMsg(Session session, BaseControlDTO msg, HttpStatus status) {
        msg.setCode(status.value());
        msg.setData(null);
        session.sendText(JSONObject.toJSONString(msg));
    }
}
