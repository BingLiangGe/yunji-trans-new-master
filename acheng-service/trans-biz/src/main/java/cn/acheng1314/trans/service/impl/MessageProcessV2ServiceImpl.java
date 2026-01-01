package cn.acheng1314.trans.service.impl;

import acheng1314.cn.exceptions.BusinessException;
import acheng1314.cn.exceptions.CantUseVipException;
import acheng1314.cn.exceptions.NotEnoughBalanceException;
import acheng1314.cn.exceptions.NotEnoughTimesException;
import cn.acheng1314.device.enums.AppSystemCodeEnum;
import cn.acheng1314.netty.pojo.Session;
import cn.acheng1314.pay.utils.StringUtils;
import cn.acheng1314.trans.cache.VipConfigCache;
import cn.acheng1314.trans.cache.WebSocketServerCache;
import cn.acheng1314.trans.dto.WsMessageBindDTO;
import cn.acheng1314.trans.enums.ResponseStatusEnum;
import cn.acheng1314.trans.enums.WebSocketServerEnum;
import cn.acheng1314.trans.service.IMessageProcessV2Service;
import cn.acheng1314.trans.service.ITransIpRecordService;
import cn.acheng1314.trans.dto.ws.BaseModel;
import cn.acheng1314.trans.websoket.v2.service.MessageProcessFactoryV2;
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
public class MessageProcessV2ServiceImpl implements IMessageProcessV2Service {

    @Autowired
    private MessageProcessFactoryV2 messageProcessFactoryV2;

    @Autowired
    private ITransIpRecordService transIpRecordService;

    @Autowired
    private WebSocketServerCache webSocketServerCache;

    @Autowired
    private VipConfigCache vipConfigCache;

    @Override
    public void processMessage(Session session, BaseModel dto, WsMessageBindDTO bindDTO) {
        //获取操作类型，并执行具体事务
        //通过工厂模式获取对应的对象，并完成数据转换
        try {
            WebSocketServerEnum socketServerEnum = webSocketServerCache.enumEntityMap().get(dto.getAction());
            if (null == socketServerEnum) {
                log.info("翻译服务 -> 未找到对应服务, 请求前缀为{}", dto.getAction());
                throw new BusinessException(String.format("未找到对应服务, 请求前缀为%s", dto.getAction()));
            }

            //校验账户余额
            if (StringUtils.isNotBlank(dto.getPayFlag())) {
                AppSystemCodeEnum systemCodeEnum = AppSystemCodeEnum.getByName(dto.getModel());
                if (null == systemCodeEnum) {
                    throw new BusinessException(String.format("该服务暂不支持:%s", dto.getModel()));
                }
                boolean checkTimes = vipConfigCache.checkTimes(bindDTO.getDeviceTag(), dto.getModel());
                if (checkTimes) {
                    throw new NotEnoughTimesException();
                }
            }

            JSONObject data = JSONObject.parseObject(dto.getData().toString());
            if (null == data) {
                throw new BusinessException("请求内容有误，请核对参数");
            }

            String flag = data.getString("flag");
            //flag如果有值，则只在end时保存一次记录
            if (socketServerEnum.name().equals(WebSocketServerEnum.tt.name()) && (StringUtils.isBlank(flag) || flag.equals("end"))) {
                transIpRecordService.updateLangTop(bindDTO.getIp(), data.getLong("fromId"), data.getLong("toId"), socketServerEnum, bindDTO.getDeviceTag());
            }

            messageProcessFactoryV2.getService(socketServerEnum.name()).processMessage(session, dto, bindDTO);
        } catch (Exception e) {
            log.info("webSocket -> 用户{}设备号{}处理{}异常：", session.id().asLongText(), bindDTO.getDeviceTag(), dto.getAction(), e);
            checkError(e, session, dto);
        }
    }

    @Override
    public void sendValidFailedMsg(Session session, BaseModel msg) {
        msg.setCode(HttpStatus.BAD_REQUEST.value());
        msg.setData(null);
        session.sendText(JSONObject.toJSONString(msg));
    }

    public void sendExceptionMsg(Session session, BaseModel msg, int code) {
        msg.setCode(code);
        msg.setData(null);
        session.sendText(JSONObject.toJSONString(msg));
    }

    //异常处理
    private void checkError(Exception e, Session session, BaseModel msg){
        if (e instanceof NotEnoughTimesException){
            sendExceptionMsg(session, msg, ResponseStatusEnum.NOT_ENOUGH_TIMES.getCode());
        }else if (e instanceof NotEnoughBalanceException){
            sendExceptionMsg(session, msg, ResponseStatusEnum.NOT_ENOUGH_BALANCE.getCode());
        }else if (e instanceof CantUseVipException){
            sendExceptionMsg(session, msg, ResponseStatusEnum.CANT_USE_VIP.getCode());
        }else {
            sendExceptionMsg(session, msg, HttpStatus.INTERNAL_SERVER_ERROR.value());
        }
    }
}
