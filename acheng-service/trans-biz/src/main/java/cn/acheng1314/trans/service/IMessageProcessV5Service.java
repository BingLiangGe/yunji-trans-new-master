package cn.acheng1314.trans.service;


import cn.acheng1314.netty.pojo.Session;
import cn.acheng1314.trans.dto.WsMessageBindDTO;
import cn.acheng1314.trans.dto.ws.BaseModel;

public interface IMessageProcessV5Service {

    /**
     * 处理消息
     *  @param session
     * @param message
     * @param bindDTO
     */
    void processMessage(Session session, String message, WsMessageBindDTO bindDTO);
}
