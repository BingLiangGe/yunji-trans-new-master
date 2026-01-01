package cn.acheng1314.trans.websoket.direct.core.abstracts;

import acheng1314.cn.util.okhttp.HttpMethod;
import acheng1314.cn.util.okhttp.OkUtil;
import lombok.extern.slf4j.Slf4j;
import okhttp3.Response;
import okhttp3.WebSocket;
import okhttp3.WebSocketListener;
import okio.ByteString;

import javax.annotation.Nullable;

/**
 * 网优连接抽象类，主要控制单机连接或者多节点连接
 */
@Slf4j
public abstract class AbstractClient extends WebSocketListener {

    private WebSocket webSocket;

    public Boolean isCon = Boolean.FALSE;

    protected void init(String url) {
        this.webSocket = OkUtil.instance(url)
                .method(HttpMethod.WS)
                .header("Sec-WebSocket-Version", "13")
                .initWs(this);
    }

    void close() {
        if (webSocket.close(1001, "close")) webSocket.cancel();
        log.info("OkWebSocket AbstractClient -> 关闭连接");
    }

    public Boolean send(String text) {
        return webSocket.send(text);
    }

    public Boolean send(ByteString bytes) {
        return webSocket.send(bytes);
    }

    public void onOpen(WebSocket webSocket, Response response) {
        super.onOpen(webSocket, response);
    }

    @Override
    public void onMessage(WebSocket webSocket, String text) {
        super.onMessage(webSocket, text);
    }

    @Override
    public void onMessage(WebSocket webSocket, ByteString bytes) {
        super.onMessage(webSocket, bytes);
    }

    @Override
    public void onClosing(WebSocket webSocket, int code, String reason) {
        super.onClosing(webSocket, code, reason);
    }

    @Override
    public void onClosed(WebSocket webSocket, int code, String reason) {
        super.onClosed(webSocket, code, reason);
    }

    @Override
    public void onFailure(WebSocket webSocket, Throwable t, @Nullable Response response) {
        super.onFailure(webSocket, t, response);
    }

    public abstract void checkCon();
}