package cn.acheng1314.trans.websoket.direct.core.impl;

import cn.acheng1314.trans.websoket.direct.core.abstracts.AbstractWangYouWsClient;
import cn.acheng1314.trans.websoket.direct.core.Observer;
import cn.acheng1314.trans.websoket.direct.core.Subject;
import cn.acheng1314.trans.websoket.direct.core.enums.HeartbeatEnum;
import cn.acheng1314.trans.websoket.direct.core.model.MessageInfo;
import lombok.extern.slf4j.Slf4j;
import okhttp3.Response;
import okhttp3.WebSocket;

import javax.annotation.Nullable;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

@Slf4j
public class HeartbeatWsClientImpl extends AbstractWangYouWsClient {

    private final Subject sub;

    ScheduledExecutorService executorService = Executors.newSingleThreadScheduledExecutor();

    public HeartbeatWsClientImpl(String appid, String apiKey, String url, Observer ob) {
        super(appid, apiKey, url);
        sub = new Subject().attach(ob);
        executorService.scheduleAtFixedRate(() -> {
//            log.error("心跳检查 -> 链接状态： {}", isCon);
            checkCon();
        }, 0, 2, TimeUnit.SECONDS);
    }

    @Override
    public void onOpen(WebSocket webSocket, Response response) {
        isCon = true;
        sub.setMsg(MessageInfo.success(HeartbeatEnum.OPEN.name(), null, null));
        super.onOpen(webSocket, response);
    }

    @Override
    public void onClosing(WebSocket webSocket, int code, String reason) {
//        log.error("心跳异常 -> 链接关闭");
        isCon = false;
        webSocket.cancel();
        webSocket.close(1001, "close");
        sub.setMsg(MessageInfo.fail(HeartbeatEnum.CLOSE.name(), null, null));
        super.onClosing(webSocket, code, reason);
    }

    @Override
    public void onClosed(WebSocket webSocket, int code, String reason) {
//        log.error("心跳异常 -> 链接关闭");
        isCon = false;
        webSocket.cancel();
        webSocket.close(1001, "close");
        sub.setMsg(MessageInfo.fail(HeartbeatEnum.CLOSE.name(), null, null));
    }

    @Override
    public void onFailure(WebSocket webSocket, Throwable t, @Nullable Response response) {
//        log.error("心跳异常 -> 链接关闭");
        isCon = false;
        webSocket.cancel();
        webSocket.close(1001, "close");
        sub.setMsg(MessageInfo.fail(HeartbeatEnum.CLOSE.name(), null, null));
    }

    @Override
    public void checkCon() {
        if (!isCon) super.init(initUrl());
    }
}