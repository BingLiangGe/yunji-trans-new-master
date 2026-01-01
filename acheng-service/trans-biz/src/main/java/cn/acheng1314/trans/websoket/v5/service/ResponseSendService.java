package cn.acheng1314.trans.websoket.v5.service;

public interface ResponseSendService {

    /**
     * 回调通知客户端路由
     * @param seq
     * @param message
     */
    void responseSend(String seq, String message);

}
