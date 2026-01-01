package com.yunji.ws.service;

import com.yunji.ws.pojo.Session;

public interface IMessageProcessService {

    /**
     * 处理消息
     *
     * @param session
     * @param message
     */
    void processMessage(Session session, String message);


    /**
     * 消息出错处理
     *
     * @param session
     * @param msg
     */
    void sendValidFailedMsg(Session session, String msg);
}
