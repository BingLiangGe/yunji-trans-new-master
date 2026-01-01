package cn.acheng1314.trans.websoket.v2.service;


import cn.acheng1314.netty.pojo.Session;
import cn.acheng1314.trans.dto.WsMessageBindDTO;
import cn.acheng1314.trans.dto.ws.BaseModel;

/**
 * 消息实际处理
 *
 * @author cheng
 */
public interface IMessageV2Service {
    /**
     * asr/tts 传输标记：开始，进行中，结束
     */
    String startFlag = "start";
    String doingFlag = "doing";
    String endFlag = "end";

    /**
     * 处理消息  直接返回
     *
     * @param session
     * @param bindDTO
     * @return
     */
    void processMessage(Session session, BaseModel baseModel, WsMessageBindDTO bindDTO);
}
