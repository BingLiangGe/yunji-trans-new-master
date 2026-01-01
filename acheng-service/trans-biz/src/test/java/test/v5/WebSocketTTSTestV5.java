package test.v5;

import acheng1314.cn.util.SnowFlake;
import acheng1314.cn.util.okhttp.HttpMethod;
import acheng1314.cn.util.okhttp.OkUtil;
import cn.acheng1314.trans.dto.ws.v5.TTControlDTO;
import cn.acheng1314.trans.dto.ws.v5.TTSControlDTO;
import cn.acheng1314.trans.enums.ActionEnum;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import okhttp3.Response;
import okhttp3.WebSocket;
import okhttp3.WebSocketListener;
import okio.ByteString;

/**
 * @Title:
 * @Author: X-TAN
 * @Date: 2020/5/11 21:59
 * @Version: 1.0
 */
@Slf4j
public class WebSocketTTSTestV5 {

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
                log.info(text);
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
//        WebSocket webSocket = OkUtil.instance("ws://testhktransws.yunjivip.cn?deviceTag=862515545606669&sdkVersion=v5&type=win").initWs(listener);
        WebSocket webSocket = OkUtil.instance("ws://localhost:7999?deviceTag=30&sdkVersion=v5&type=win").method(HttpMethod.WS).initWs(listener);
//        WebSocket webSocket = OkUtil.instance("ws://wshk.yunjivip.cn?deviceTag=862515545606669&sdkVersion=v5").initWs(listener);
        Thread.sleep(5000);
        TTSControlDTO dto = new TTSControlDTO();
        dto.setData("搞快点");
        dto.setAudioFormat("mp3");
        dto.setSeq(SnowFlake.nextId() + "");
        dto.setTo(122);
        dto.setAction(ActionEnum.tts.name());
        log.info(JSONObject.toJSONString(dto));
        webSocket.send(dto.toJSONString());
    }
}

