package test.v1;

import acheng1314.cn.util.SnowFlake;
import acheng1314.cn.util.okhttp.OkUtil;
import cn.acheng1314.trans.dto.ControlDTO;
import cn.acheng1314.trans.dto.StringMsgDTO;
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
public class WebSocketASRTestV1 {

    @SneakyThrows
    public static void main(String[] args) {
        ControlDTO dto = new ControlDTO();
        StringMsgDTO msgDTO = new StringMsgDTO();
        msgDTO.setToId(26L);
        msgDTO.setFromId(26L);
        dto.setData(msgDTO);
        dto.setAction("asr");
        dto.setAsrAudioFormat("pcm");
        dto.setFlag("start");
        dto.setSeq(SnowFlake.nextId() + "");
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
        WebSocket webSocket = OkUtil.instance("ws://localhost:7999?imei=202004170302125&sign=df158f687fe68ead4d2f9576eece3e8dc3cc7cbdff4287632679b7b9dfe08867e386dd2ce109831cc6dc7f8fc85b22b623b7365894bd65957cba4da8628c99bd&vs=v1.0.0").initWs(listener);
    }
}

