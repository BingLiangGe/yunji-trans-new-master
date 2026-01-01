package test.v2;

import acheng1314.cn.util.Byte2StringUtil;
import acheng1314.cn.util.okhttp.OkUtil;
import acheng1314.cn.util.okhttp.utils.FileUtil;
import cn.acheng1314.trans.dto.ws.BaseModel;
import cn.acheng1314.trans.dto.ws.CWModel;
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
public class WebSocketCWTestV2 {

    public static void main(String[] args) {

        BaseModel baseModel = new BaseModel();
        baseModel.setAction("trans_cw");
        baseModel.setSeq(System.currentTimeMillis() + "");
        CWModel cwModel = new CWModel();
        cwModel.setFromId(16);
        cwModel.setToId(122);
        cwModel.setData("hello aaa. I am chinese.");
        baseModel.setData(cwModel);

        String request = JSON.toJSONString(baseModel);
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
                super.onMessage(webSocket, text);
                log.info(text);
                BaseModel baseModel = JSON.parseObject(text, BaseModel.class);
                if (baseModel.getCode() != 200) return;
                JSONObject jsonObject = JSON.parseObject(baseModel.getData().toString());
                if (jsonObject.getString("step").equals("TT")) {
                    log.info(jsonObject.toJSONString());
                }

                if (jsonObject.getString("step").equals("TTS")) {
                    TTSModel ttsModel = JSON.parseObject(baseModel.getData().toString(), TTSModel.class);
                    switch (ttsModel.getFlag()) {
                        case "start": {
                            log.info("start:{}", text);
                            return;
                        }
                        case "doing": {
                            byte[] bytes = Byte2StringUtil.hexStringToByteArray(ttsModel.getData());
                            log.info("开始返回音频数据:{}, {}", bytes.length, LocalDateTime.now());
                            byteArrayOutputStream.write(bytes);
                            return;
                        }
                        case "end": {
                            log.info("音频传输结束");
                            FileUtil.bytes2File(byteArrayOutputStream.toByteArray(), "/Users/x-tan/Desktop/ko.wav");
                            byteArrayOutputStream.flush();
                            byteArrayOutputStream.close();
                        }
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
        OkUtil.instance("ws://localhost:7999?deviceTag=862515545606669&sdkVersion=v2&isCompress=false&isEncrypt=false&ttsGender=MAN").initWs(listener).send(request);
        //OkUtil.instance("ws://192.168.0.200:7999?deviceTag=862515545606669&sdkVersion=v2&isCompress=false&isEncrypt=false&ttsGender=MAN").initWs(listener).send(request);
//        OkUtil.instance("ws://testhktransws.yunjivip.cn?deviceTag=861254656605569&version=1.0.0").initWs(listener).send(request);
    }
}

