package cn.acheng1314.youdao.utils;

import lombok.extern.slf4j.Slf4j;

import javax.websocket.*;
import java.io.IOException;

@ClientEndpoint
@Slf4j
public class Websocket {

    private void print(Object obj) {
        System.out.println(obj.toString());
    }

    Session session;

    @OnOpen
    public void onOpen(Session session) {
        print("Connect to endpoint: " + session.getBasicRemote());
        this.session = session;
    }

    @OnMessage
    public void onMessage(String message) throws IOException {
        log.info("返回结果: {}", message);
        if (message.contains("\"errorCode\":\"304\"")) {
            onClose();
        }

    }

    @OnError
    public void onError(Throwable throwable) {
        throwable.printStackTrace();
    }

    @OnClose
    public void onClose() throws IOException {
        if (this.session.isOpen()) {
            this.session.close();
        }
        print("session close");
        System.exit(0);
    }

}