package test.v1;

import acheng1314.cn.util.SnowFlake;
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

import java.io.ByteArrayOutputStream;

/**
 * @Title:
 * @Author: X-TAN
 * @Date: 2020/5/11 21:59
 * @Version: 1.0
 */
@Slf4j
public class WebSocketTSTestV1 {

    @SneakyThrows
    public static void main(String[] args) {
        ControlDTO dto = new ControlDTO();
        dto.setAction("ts");
        dto.setSeq(SnowFlake.nextId()+"");
        StringMsgDTO atsModel = new StringMsgDTO();
        atsModel.setFromId(122L);
        atsModel.setToId(26L);
        atsModel.setData("你好");
        dto.setReturnDataType("URL");
        dto.setData(atsModel);
        //dto.setReceiver("123050610170001");
        dto.setTtsAudioFormat("mp3");
        WebSocketListener listener = new WebSocketListener() {
            @Override
            public void onOpen(WebSocket webSocket, Response response) {
                log.info("已经连接");
                super.onOpen(webSocket, response);
            }

            final ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();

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
//        WebSocket webSocket = OkUtil.instance("ws://testhktransws.yunjivip.cn?deviceTag=862515545606669").initWs(listener);
        WebSocket webSocket = OkUtil.instance("ws://wshk.yunjivip.cn?deviceTag=862515545606669").initWs(listener);
        Thread.sleep(5000);
        webSocket.send(JSON.toJSONString(dto));
        log.info(JSON.toJSONString(dto));
    }
}

