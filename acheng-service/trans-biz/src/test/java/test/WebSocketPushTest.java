package test;

import acheng1314.cn.util.Byte2StringUtil;
import acheng1314.cn.util.okhttp.OkUtil;
import cn.acheng1314.trans.dto.ControlDTO;
import cn.acheng1314.trans.dto.StringMsgDTO;
import com.alibaba.fastjson.JSON;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import okhttp3.Response;
import okhttp3.WebSocket;
import okhttp3.WebSocketListener;
import okio.ByteString;

import java.io.FileInputStream;


@Slf4j
public class WebSocketPushTest {

    @SneakyThrows
    public static void main(String[] args) {

        WebSocketListener listener = new WebSocketListener() {
            @Override
            public void onOpen(WebSocket webSocket, Response response) {
                log.info("已经连接");
                super.onOpen(webSocket, response);
            }
            @SneakyThrows
            @Override
            public void onMessage(WebSocket webSocket, String text) {
                System.out.println(text);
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
            public void onFailure(WebSocket webSocket, Throwable t, Response response) {
                super.onFailure(webSocket, t, response);
            }
        };
//        WebSocket webSocket = OkUtil.instance("ws://wshk.yunjivip.cn?deviceTag=test123456789&asrAudioFormat=pcm&sdkVersion=v2").initWs(listener);
        WebSocket webSocket = OkUtil.instance("ws://localhost:7999?deviceTag=34&asrAudioFormat=pcm&sdkVersion=v2").initWs(listener);
        webSocket.send(JSON.toJSONString("dto"));
    }
}

