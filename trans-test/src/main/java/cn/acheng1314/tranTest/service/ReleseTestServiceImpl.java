package cn.acheng1314.tranTest.service;

import acheng1314.cn.enums.AudioFormatEnum;
import acheng1314.cn.util.Byte2StringUtil;
import acheng1314.cn.util.okhttp.OkUtil;
import cn.acheng1314.tranTest.config.TransServerConfig;
import cn.acheng1314.trans.dto.ControlDTO;
import cn.acheng1314.trans.dto.StringMsgDTO;
import com.alibaba.fastjson.JSON;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import okhttp3.Response;
import okhttp3.WebSocket;
import okhttp3.WebSocketListener;
import okio.ByteString;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.io.ByteArrayInputStream;
import java.io.FileInputStream;

/**
 * 调用websocket，打印日志，实现调用检查测试
 */
@Slf4j
@Service
public class ReleseTestServiceImpl {

    @Autowired
    private TransServerConfig config;

    @SneakyThrows
    @Async
    public void asr(String filePath, Integer langCode, AudioFormatEnum formatEnum) {
        ControlDTO dto = new ControlDTO();
        StringMsgDTO msgDTO = new StringMsgDTO();
        msgDTO.setToId(langCode.longValue());
        msgDTO.setFromId(langCode.longValue());
        dto.setData(msgDTO);
        dto.setAction("asr");
        dto.setFlag("start");
        dto.setSeq(System.currentTimeMillis() + "_" + config.getDeviceTag());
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
        String url = String.format("%s?deviceTag=%s&asrAudioFormat=%s&sdkVersion=v2", config.getWsHost(), config.getDeviceTag(), formatEnum.getValue());
        WebSocket webSocket = OkUtil.instance(url).initWs(listener);
        webSocket.send(JSON.toJSONString(dto));
        byte[] bytes = new byte[1024];
        FileInputStream fileInputStream = new FileInputStream(filePath);
        dto.setFlag("doing");
        while (fileInputStream.read(bytes) != -1) {
            msgDTO.setData(Byte2StringUtil.byteArrayToHexString(bytes));
            webSocket.send(JSON.toJSONString(dto));
        }
        dto.setFlag("end");
        msgDTO.setData(null);
        webSocket.send(JSON.toJSONString(dto));
    }

    @Async
    public void tt(String text, Integer from, Integer to) {
        ControlDTO baseServerModel = new ControlDTO();
        baseServerModel.setAction("tt");
        baseServerModel.setSeq(System.currentTimeMillis() + "_" + config.getDeviceTag());

        StringMsgDTO ttModel = new StringMsgDTO();
        ttModel.setFromId(from.longValue());
        ttModel.setToId(to.longValue());
        ttModel.setData(text);
        baseServerModel.setData(ttModel);

        String request = JSON.toJSONString(baseServerModel);
        System.out.println(request);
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
            public void onFailure(WebSocket webSocket, Throwable t, Response response) {
                super.onFailure(webSocket, t, response);
            }
        };
        OkUtil.instance(String.format("%s?deviceTag=%s&sdkVersion=v2", config.getWsHost(), config.getDeviceTag())).initWs(listener).send(request);
    }

    @Async
    public void tts(String text, Integer langCode) {
        ControlDTO dto = new ControlDTO();
        StringMsgDTO msgDTO = new StringMsgDTO();
        msgDTO.setToId(langCode.longValue());
        msgDTO.setFromId(langCode.longValue());
        msgDTO.setData(text);

        dto.setData(msgDTO);
        dto.setAction("tts");
        dto.setSeq(System.currentTimeMillis() + "_" + config.getDeviceTag());

        String request = JSON.toJSONString(dto);

        WebSocketListener listener = new WebSocketListener() {
            @Override
            public void onOpen(WebSocket webSocket, Response response) {
                log.info("已经连接");
                super.onOpen(webSocket, response);
            }

            @SneakyThrows
            @Override
            public void onMessage(WebSocket webSocket, String text) {
                ControlDTO controlDTO = JSON.parseObject(text, ControlDTO.class);
                switch (controlDTO.getFlag()) {
                    case "start": {
                        log.info("start:{}", text);
                        return;
                    }
                    case "doing": {
                        return;
                    }
                    case "end": {
                        log.info("音频传输结束");
                    }
                }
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
        OkUtil.instance(String.format("%s?deviceTag=%s&sdkVersion=v2", config.getWsHost(), config.getDeviceTag())).initWs(listener).send(request);
    }
}
