package cn.acheng1314.trans.service;


import cn.acheng1314.netty.pojo.Session;
import cn.acheng1314.trans.dto.ws.BaseModel;
import cn.acheng1314.trans.dto.WsMessageBindDTO;

public interface IMessageProcessV2Service {

    /**
     * 处理消息
     *  @param session
     * @param dto
     * @param bindDTO
     */
    void processMessage(Session session, BaseModel dto, WsMessageBindDTO bindDTO);


    /**
     * 消息出错处理
     *
     * @param session
     * @param msg
     */
    void sendValidFailedMsg(Session session, BaseModel msg);
}
