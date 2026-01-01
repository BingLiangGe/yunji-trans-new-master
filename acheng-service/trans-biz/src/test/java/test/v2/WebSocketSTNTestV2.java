package test.v2;

import acheng1314.cn.enums.AudioFormatEnum;
import acheng1314.cn.util.Byte2StringUtil;
import acheng1314.cn.util.okhttp.OkUtil;
import cn.acheng1314.trans.dto.ws.BaseModel;
import cn.acheng1314.trans.dto.ws.STNModel;
import cn.acheng1314.wangyou.WangYouWebSocketFactory;
import cn.acheng1314.wangyou.enums.ImeiEnum;
import cn.acheng1314.wangyou.model.WYMobileAuthDevice;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import okhttp3.Response;
import okhttp3.WebSocket;
import okhttp3.WebSocketListener;
import okio.ByteString;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;

/**
 * @Title:
 * @Author: X-TAN
 * @Date: 2020/5/11 21:59
 * @Version: 1.0
 */
@Slf4j
public class WebSocketSTNTestV2 {

    @SneakyThrows
    public static void main(String[] args) {
        BaseModel dto = new BaseModel();
        STNModel stnModel = new STNModel();
        stnModel.setFromId(122);
        stnModel.setAudioFormat(AudioFormatEnum.PCM.getValue());
        stnModel.setToId(26);
        stnModel.setFlag("start");
        dto.setData(stnModel);
        dto.setAction("trans_stn");
        WYMobileAuthDevice authDevice = new WYMobileAuthDevice();
        authDevice.setImei(ImeiEnum.values()[0].getValue());
        authDevice.setAppPackage("com.magic.sdk");
        authDevice.setAndroid(23);
        authDevice.setWidth(240);
        authDevice.setHeight(320);
        authDevice.setAppVer("1.0");
        authDevice.setAppName("Sdk_test");
        authDevice.setAndroid_id("c8e196142d1c6358");
        dto.setToken(WangYouWebSocketFactory.instance().createRequestToken(authDevice));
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
        WebSocket webSocket = OkUtil.instance("ws://testhktransws.yunjivip.cn?deviceTag=862515545606669&sdkVersion=v3").initWs(listener);
        //WebSocket webSocket = OkUtil.instance("ws://localhost:7999?deviceTag=862515545606669&sdkVersion=v3").initWs(listener);
        webSocket.send(start);
        Path path = Paths.get("/Users/x-tan/Desktop/test.pcm");
        byte[] audioBytes = Files.readAllBytes(path);
        try {
            int filePos = 0;
            stnModel.setFlag("doing");
            while (filePos < audioBytes.length) {
                int copyLength = Math.min(audioBytes.length - filePos, 8192);
                byte[] audio = Arrays.copyOfRange(audioBytes, filePos, filePos + copyLength);
                filePos += copyLength;
                stnModel.setData(Byte2StringUtil.byteArrayToHexString(audio));
                dto.setData(stnModel);
                webSocket.send(JSON.toJSONString(dto));
                Thread.sleep(100);
            }
        } catch (Exception e) {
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
