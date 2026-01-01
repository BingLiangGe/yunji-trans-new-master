package com.yunji.ws.service;


import com.yunji.ws.dto.ControlDTO;
import com.yunji.ws.pojo.Session;

/**
 * 消息实际处理
 *
 * @author cheng
 */
public interface IMessageService {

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
     * @return
     */
    void processMessage(Session session, ControlDTO message);
}
