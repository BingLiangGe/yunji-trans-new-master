package test.v2;

import acheng1314.cn.util.okhttp.OkUtil;
import cn.acheng1314.trans.dto.ws.BaseModel;
import cn.acheng1314.trans.dto.ws.TTSModel;
import cn.acheng1314.wangyou.WangYouWebSocketFactory;
import cn.acheng1314.wangyou.model.WYMobileAuthDevice;
import com.alibaba.fastjson.JSON;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import okhttp3.Response;
import okhttp3.WebSocket;
import okhttp3.WebSocketListener;
import okio.ByteString;

import java.io.ByteArrayOutputStream;
import java.util.stream.Stream;

/**
 * @Title:
 * @Author: X-TAN
 * @Date: 2020/5/11 21:59
 * @Version: 1.0
 */
@Slf4j
public class WebSocketTTSUrlTestV2 {

    public static void main(String[] args) {
        BaseModel baseServerModel = new BaseModel();
        baseServerModel.setAction("trans_tts_url");
        baseServerModel.setSeq(System.currentTimeMillis() + "_" + "202004136000002");

        TTSModel ttsServerModel = new TTSModel();
        ttsServerModel.setFromId(26);
        ttsServerModel.setData("我是有道我是有道我adgfsdfkg");
        baseServerModel.setData(ttsServerModel);
        WYMobileAuthDevice authDevice = new WYMobileAuthDevice();
        authDevice.setImei("860220090800022");
        authDevice.setAppPackage("com.yunji.f02");
        authDevice.setAndroid(23);
        authDevice.setWidth(240);
        authDevice.setHeight(320);
        authDevice.setSn("862516003370765");
        authDevice.setAppVer("186");
        authDevice.setAppName("F02");
        authDevice.setAndroid_id("b05f81f8467da70f");
        baseServerModel.setToken(WangYouWebSocketFactory.instance().createRequestToken(authDevice));
        String request = JSON.toJSONString(baseServerModel);
        log.info("上送报文：{}", request);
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

//        Stream.iterate(0, j -> j + 1).limit(1000).parallel().forEach(item -> {
                    OkUtil.instance("ws://testhktransws.yunjivip.cn?deviceTag=862515545606669&sdkVersion=v3").header("x-forwarded-for", "60.122.165."+ 1).initWs(listener).send(request);
//                }
//        );
//        OkUtil.instance("ws://localhost:7999?deviceTag=202004136000002&sdkVersion=v3").header("x-forwarded-for", "45.122.165."+ 1).initWs(listener).send(request);


//        OkUtil.instance("ws://192.168.0.200:7999?deviceTag=862515545606669&sdkVersion=v2&isCompress=false&isEncrypt=false&ttsGender=MAN").initWs(listener).send(request);
    }
}

