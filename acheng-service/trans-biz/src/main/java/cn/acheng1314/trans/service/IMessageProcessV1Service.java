package cn.acheng1314.trans.service;


import cn.acheng1314.netty.pojo.Session;
import cn.acheng1314.trans.dto.ControlDTO;
import cn.acheng1314.trans.dto.WsMessageBindDTO;

public interface IMessageProcessV1Service {

    /**
     * 处理消息
     *  @param session
     * @param dto
     * @param bindDTO
     */
    void processMessage(Session session, ControlDTO dto, WsMessageBindDTO bindDTO);


    /**
     * 消息出错处理
     *
     * @param session
     * @param msg
     */
    void sendValidFailedMsg(Session session, ControlDTO msg);
}
