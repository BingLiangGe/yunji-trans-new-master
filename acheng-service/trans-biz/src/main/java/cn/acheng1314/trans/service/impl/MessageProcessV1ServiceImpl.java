package cn.acheng1314.trans.service.impl;

import cn.acheng1314.netty.pojo.Session;
import cn.acheng1314.pay.utils.StringUtils;
import cn.acheng1314.trans.cache.WebSocketServerCache;
import cn.acheng1314.trans.dto.ControlDTO;
import cn.acheng1314.trans.dto.WsMessageBindDTO;
import cn.acheng1314.trans.enums.WebSocketServerEnum;
import cn.acheng1314.trans.service.IMessageProcessV1Service;
import cn.acheng1314.trans.service.ITransIpRecordService;
import cn.acheng1314.trans.websoket.v1.MessageProcessFactoryV1;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

/**
 * 消息处理
 */
@Slf4j
@Service
public class MessageProcessV1ServiceImpl implements IMessageProcessV1Service {

    @Autowired
    private MessageProcessFactoryV1 messageProcessFactoryV1;

    @Autowired
    private ITransIpRecordService transIpRecordService;

    @Autowired
    private WebSocketServerCache webSocketServerCache;

    @Override
    public void processMessage(Session session, ControlDTO dto, WsMessageBindDTO bindDTO) {
        long startTime = System.currentTimeMillis();


        //获取操作类型，并执行具体事务
        //通过工厂模式获取对应的对象，并完成数据转换
        try {
            WebSocketServerEnum socketServerEnum = WebSocketServerEnum.getEnum(dto.getAction());

            String flag = dto.getFlag();
            if (socketServerEnum.name().equals(WebSocketServerEnum.tt.name()) && (StringUtils.isBlank(flag) || flag.equals("end"))) {
                transIpRecordService.updateLangTop(bindDTO.getIp(), dto.getData().getFromId(), dto.getData().getToId(), socketServerEnum, bindDTO.getDeviceTag());
            }

            messageProcessFactoryV1.getService(dto.getAction()).processMessage(session, dto, bindDTO);
        } catch (Exception e) {
            log.info("翻译服务 -> ws用户{}处理{}异常：", session.id().asLongText(), dto.getAction(), e);
            sendExceptionMsg(session, dto);
        }
        log.debug("ws翻译 -> ws收到结果，当前操作：{}，处理耗时：{}", dto.getAction(), System.currentTimeMillis() - startTime);

    }

    @Override
    public void sendValidFailedMsg(Session session, ControlDTO msg) {
        msg.setCode(HttpStatus.BAD_REQUEST.value());
        msg.setData(null);
        msg.setMethod("response");
        session.sendText(JSONObject.toJSONString(msg));
    }

    public void sendExceptionMsg(Session session, ControlDTO msg) {
        msg.setCode(HttpStatus.INTERNAL_SERVER_ERROR.value());
        msg.setData(null);
        msg.setMethod("response");
        session.sendText(JSONObject.toJSONString(msg));
    }
}
