package cn.acheng1314.tranTest.service;

import acheng1314.cn.enums.AudioFormatEnum;
import acheng1314.cn.util.Byte2StringUtil;
import acheng1314.cn.util.okhttp.OkUtil;
import acheng1314.cn.util.okhttp.utils.FileUtil;
import cn.acheng1314.tranTest.config.TransServerConfig;
import cn.acheng1314.trans.dto.ws.*;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import okhttp3.Response;
import okhttp3.WebSocket;
import okhttp3.WebSocketListener;
import okio.ByteString;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.io.*;
import java.time.LocalDateTime;

/**
 * 调用websocket，打印日志，实现调用检查测试
 */
@Slf4j
@Service
public class TransTestServiceImpl {

    @Autowired
    private TransServerConfig config;

    @SneakyThrows
    @Async
    public void asr(byte[] file, Integer langCode, AudioFormatEnum formatEnum) {
        BaseModel dto = new BaseModel();
        dto.setAction("trans_asr");
        dto.setSeq(System.currentTimeMillis() + "");

        ASRModel asrModel = new ASRModel();
        asrModel.setFromId(langCode);
        asrModel.setAudioFormat(formatEnum.getValue());
        asrModel.setFlag("start");
        dto.setData(asrModel);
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
        WebSocket webSocket = OkUtil.instance(String.format("%s?deviceTag=%s&sdkVersion=v2", config.getWsHost(), config.getDeviceTag())).initWs(listener);
        webSocket.send(JSON.toJSONString(dto));
        ByteArrayInputStream byteArrayInputStream = new ByteArrayInputStream(file);
        byte[] bytes = new byte[1024];
        try {
            while (-1 != byteArrayInputStream.read(bytes)) {
                asrModel.setFlag("doing");
                asrModel.setData(Byte2StringUtil.byteArrayToHexString(bytes));
                dto.setData(asrModel);
                webSocket.send(JSON.toJSONString(dto));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        asrModel.setFlag("end");
        asrModel.setData(null);
        dto.setData(asrModel);
        webSocket.send(JSONObject.toJSONString(dto));
    }

    @Async
    public void tt(String text, Integer from, Integer to) {
        BaseModel baseServerModel = new BaseModel();
        baseServerModel.setAction("trans_tt");
        baseServerModel.setSeq(System.currentTimeMillis() + "");
        TTModel ttModel = new TTModel();
        ttModel.setFromId(from);
        ttModel.setToId(to);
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
        BaseModel baseServerModel = new BaseModel();
        baseServerModel.setAction("trans_tts");
        baseServerModel.setSeq(System.currentTimeMillis() + "");

        TTSModel ttsServerModel = new TTSModel();
        ttsServerModel.setFromId(langCode);
        ttsServerModel.setData(text);
        baseServerModel.setData(ttsServerModel);

        String request = JSON.toJSONString(baseServerModel);
        System.out.println("start" + request);
        WebSocketListener listener = new WebSocketListener() {
            @Override
            public void onOpen(WebSocket webSocket, Response response) {
                log.info("已经连接");
                super.onOpen(webSocket, response);
            }
            @SneakyThrows
            @Override
            public void onMessage(WebSocket webSocket, String text) {
                BaseModel baseServerModel1 = JSON.parseObject(text, BaseModel.class);
                TTSModel ttsServerModel1 = JSONObject.parseObject(baseServerModel1.getData().toString(), TTSModel.class);
                switch (ttsServerModel1.getFlag()) {
                    case "start": {
                        log.info("start:{}", text);
                        return;
                    }
                    case "doing": {
                        byte[] bytes = Byte2StringUtil.hexStringToByteArray(ttsServerModel1.getData());
                        log.info("doing开始返回音频数据:{}, {}", bytes.length, LocalDateTime.now());
                        return;
                    }
                    case "end": {
                        log.info("音频传输结束");
                        System.exit(0);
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
    @Async
    public void stn(String filePath, String text, Integer from, Integer to, AudioFormatEnum formatEnum) {
        BaseModel dto = new BaseModel();
        STNModel stnModel = new STNModel();
        stnModel.setFromId(from);
        stnModel.setAudioFormat(formatEnum.getValue());
        stnModel.setToId(to);
        stnModel.setFlag("start");

        dto.setData(stnModel);
        dto.setAction("trans_stn");
        dto.setSeq(System.currentTimeMillis()+"");

        String start = JSON.toJSONString(dto);
        System.out.println(start);
        WebSocketListener listener = new WebSocketListener() {
            @Override
            public void onOpen(WebSocket webSocket, Response response) {
                log.info("已经连接");
                super.onOpen(webSocket, response);
            }

            @SneakyThrows
            @Override
            public void onMessage(WebSocket webSocket, String text) {
                log.info("返回数据：{}", text);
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
                log.info("已经关闭");
                super.onClosed(webSocket, code, reason);
            }

            @Override
            public void onFailure(WebSocket webSocket, Throwable t, Response response) {
                super.onFailure(webSocket, t, response);
            }
        };
        WebSocket webSocket =  OkUtil.instance(String.format("%s?deviceTag=%s&sdkVersion=v2", config.getWsHost(), config.getDeviceTag())).initWs(listener);
        webSocket.send(start);
        try {
            InputStream inputStream = new FileInputStream(filePath);
            byte[] bytes = new byte[1024];
            while ((inputStream.read(bytes)) != -1) {
                stnModel.setFlag("doing");
                stnModel.setData(Byte2StringUtil.byteArrayToHexString(bytes));
                dto.setData(stnModel);
                String string = JSON.toJSONString(dto);
                webSocket.send(string);
                Thread.sleep(40);
            }
            inputStream.close();
        } catch (IOException | InterruptedException e) {
            e.printStackTrace();
        }
        stnModel.setFlag("end");
        stnModel.setData(null);
        dto.setData(stnModel);
        String string = JSON.toJSONString(dto);
        System.out.println("end" + string);
        webSocket.send(string);
    }
}
