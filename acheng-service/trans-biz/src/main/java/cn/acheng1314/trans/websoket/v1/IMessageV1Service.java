package cn.acheng1314.trans.websoket.v1;


import cn.acheng1314.netty.pojo.Session;
import cn.acheng1314.trans.dto.ControlDTO;
import cn.acheng1314.trans.dto.WsMessageBindDTO;

/**
 * 消息实际处理
 *
 * @author cheng
 */
public interface IMessageV1Service {

    String method = "response";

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
     * @param message
     * @param bindDTO
     * @return
     */
    void processMessage(Session session, ControlDTO message, WsMessageBindDTO bindDTO);
}
