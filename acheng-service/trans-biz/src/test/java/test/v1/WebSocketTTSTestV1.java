package test.v1;

import acheng1314.cn.util.Byte2StringUtil;
import acheng1314.cn.util.SnowFlake;
import acheng1314.cn.util.okhttp.OkUtil;
import acheng1314.cn.util.okhttp.utils.FileUtil;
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
import java.time.LocalDateTime;

@Slf4j
public class WebSocketTTSTestV1 {

    public static void main(String[] args) throws InterruptedException {
        ControlDTO dto = new ControlDTO();
        StringMsgDTO msgDTO = new StringMsgDTO();
        msgDTO.setToId(26L);
        msgDTO.setFromId(122L);
        msgDTO.setData("您已进入24小时视频监控范围，国家禁毒委员会提醒您关爱生命，远离毒品。");
        dto.setData(msgDTO);
        dto.setAction("tts");
        dto.setMethod("request");
        dto.setSeq(System.currentTimeMillis() + "_" + "862515545606669");

        String request = JSON.toJSONString(dto);

        dto.setReturnDataType("url");
        dto.setTtsAudioFormat("mp3");
        dto.setSeq(SnowFlake.nextId()+"");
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
        //OkUtil.instance("ws://192.168.0.200:7999?deviceTag=862515545606669&sdkVersion=v2&isCompress=false&isEncrypt=false&ttsGender=MAN").initWs(listener).send(request);
//        OkUtil.instance("ws://localhost:7999?deviceTag=862515545606669").initWs(listener).send(request);
//        OkUtil.instance("ws://testhktransws.yunjivip.cn?deviceTag=862515545606669").initWs(listener).send(JSON.toJSONString(dto));
        WebSocket webSocket = OkUtil.instance("ws://wshk.yunjivip.cn?deviceTag=862515545606669").initWs(listener);
        Thread.sleep(5000);
        webSocket.send(JSON.toJSONString(dto));
        log.info(JSON.toJSONString(dto));

    }
}

