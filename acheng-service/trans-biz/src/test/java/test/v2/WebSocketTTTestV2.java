package test.v2;

import acheng1314.cn.util.okhttp.OkUtil;
import cn.acheng1314.trans.dto.ws.BaseModel;
import cn.acheng1314.trans.dto.ws.TTModel;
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
public class WebSocketTTTestV2 {

    public static void main(String[] args) {
        BaseModel baseServerModel = new BaseModel();
        baseServerModel.setAction("trans_tt");
        baseServerModel.setSeq(System.currentTimeMillis() + "");

        TTModel ttModel = new TTModel();
        ttModel.setFromId(122);
        ttModel.setToId(26);
        ttModel.setData("您已进入24小时视频监控范围，国家禁毒委员会提醒您关爱生命，远离毒品。");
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
        //OkUtil.instance("ws://192.168.0.200:7999?deviceTag=862515545606669&sdkVersion=v2&isCompress=false&isEncrypt=false&ttsGender=MAN").initWs(listener).send(request);
        OkUtil.instance("ws://testhktransws.yunjivip.cn?deviceTag=862515545606669&sdkVersion=v3").header("x-forwarded-for","111.113.255.255").initWs(listener).send(request);

//        for (int i = 0; i < 40; i++) {
//            int finalI = i;
//            new Thread(()->{
//                OkUtil.instance("ws://localhost:7999?deviceTag=30&sdkVersion=v3").header("x-forwarded-for", "45.122.165."+ 1).initWs(listener).send(request);
//            }).start();
//        }
    }
}

