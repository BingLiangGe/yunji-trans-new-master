package test.v2;

import acheng1314.cn.util.Byte2StringUtil;
import acheng1314.cn.util.okhttp.OkUtil;
import acheng1314.cn.util.okhttp.utils.FileUtil;
import cn.acheng1314.trans.dto.ws.BaseModel;
import cn.acheng1314.trans.dto.ws.TTSModel;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import okhttp3.Response;
import okhttp3.WebSocket;
import okhttp3.WebSocketListener;
import okio.ByteString;

import java.io.ByteArrayOutputStream;
import java.time.LocalDateTime;

/**
 * @Title:
 * @Author: X-TAN
 * @Date: 2020/5/11 21:59
 * @Version: 1.0
 */
@Slf4j
public class WebSocketTTSTestV2 {

    public static void main(String[] args) {
        BaseModel baseServerModel = new BaseModel();
        baseServerModel.setAction("trans_tts");
        baseServerModel.setSeq(System.currentTimeMillis() + "_" + "202004136000002");

        TTSModel ttsServerModel = new TTSModel();
        ttsServerModel.setFromId(122);
        ttsServerModel.setData("您已进入24小时视频监控范围，国家禁毒委员会提醒您关爱生命，远离毒品。");
        baseServerModel.setData(ttsServerModel);

        String request = JSON.toJSONString(baseServerModel);
        System.out.println("start"+request);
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
                System.out.println(text);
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
                        byteArrayOutputStream.write(bytes);
                        return;
                    }
                    case "end": {
                        log.info("音频传输结束");
                        FileUtil.bytes2File(byteArrayOutputStream.toByteArray(), "/Users/apple/Desktop/3123123.wav");
                        byteArrayOutputStream.flush();
                        byteArrayOutputStream.close();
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
//        OkUtil.instance("ws://testhktransws.yunjivip.cn?deviceTag=862515545606669&version=1.0.0").initWs(listener).send(request);
        //OkUtil.instance("ws://192.168.0.200:7999?deviceTag=862515545606669&sdkVersion=v2&isCompress=false&isEncrypt=false&ttsGender=MAN").initWs(listener).send(request);
        OkUtil.instance("ws://localhost:7999?deviceTag=202004136000002&sdkVersion=v2").initWs(listener).send(request);
    }
}

