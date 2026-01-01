package cn.acheng1314.trans.ats.wangyou;

import cn.acheng1314.trans.ats.wangyou.model.WangYouAsrResponse;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import okhttp3.Response;
import okhttp3.WebSocket;
import okhttp3.WebSocketListener;
import org.apache.commons.lang3.StringUtils;

@Slf4j
public class WangYouWebSocketListener extends WebSocketListener {

    /**
     * 消息订阅者
     */
    private final WangYouSubscriber subscriber;

    WangYouWebSocketListener(WangYouSubscriber subscriber) {
        this.subscriber = subscriber;
    }

    @Override
    public void onOpen(WebSocket webSocket, Response response) {
        subscriber.isConnected(1, 0, null);
    }


    @Override
    public void onMessage(WebSocket webSocket, String text) {
        WangYouAsrResponse response = JSONObject.parseObject(text, WangYouAsrResponse.class);
        switch (response.getAction()) {
            case WangYouAsrResponse.ASR_START: {
                if (0 != response.getCode()) {
                    log.info("网优 -> 开始ASR异常，信息：{}", text);
                    subscriber.subscribe(Subscriber.MessageInfo.fail("ASR", "START", response.getMsg()));
                    return;
                }
                break;
            }
            case WangYouAsrResponse.SEND_AUDIO:
                break;
            case WangYouAsrResponse.ASR_END: {
                if (0 != response.getCode()) {
                    log.info("网优 -> 结束ASR异常，信息：{}", text);
                    subscriber.subscribe(Subscriber.MessageInfo.fail("ASR", "END", response.getMsg()));
                    return;
                }
                if (StringUtils.isNotBlank(response.getData())) {
                    subscriber.subscribe(Subscriber.MessageInfo.success("ASR", "END", response.getData(), response.getIsLast()));
                } else subscriber.subscribe(Subscriber.MessageInfo.fail("ASR", "END", ""));
                break;
            }
        }
        super.onMessage(webSocket, text);
    }

    @Override
    public void onClosing(WebSocket webSocket, int code, String reason) {
        super.onClosing(webSocket, code, reason);
        subscriber.isConnected(0, code, reason);
    }

    @Override
    public void onClosed(WebSocket webSocket, int code, String reason) {
        super.onClosed(webSocket, code, reason);
        subscriber.isConnected(0, code, reason);
    }

    @Override
    public void onFailure(WebSocket webSocket, Throwable t, Response response) {
        super.onFailure(webSocket, t, response);
        subscriber.isConnected(0, 0, t.getMessage());
    }
}