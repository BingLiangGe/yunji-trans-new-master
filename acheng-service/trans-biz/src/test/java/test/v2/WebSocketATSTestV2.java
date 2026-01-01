package test.v2;

import acheng1314.cn.enums.AudioFormatEnum;
import acheng1314.cn.util.Byte2StringUtil;
import acheng1314.cn.util.okhttp.OkUtil;
import acheng1314.cn.util.okhttp.utils.FileUtil;
import cn.acheng1314.trans.dto.ws.ATSModel;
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
import java.io.FileInputStream;

/**
 * @Title:
 * @Author: X-TAN
 * @Date: 2020/5/11 21:59
 * @Version: 1.0
 */
@Slf4j
public class WebSocketATSTestV2 {

    @SneakyThrows
    public static void main(String[] args) {
        BaseModel dto = new BaseModel();
        dto.setAction("trans_ats");
        dto.setSeq(System.currentTimeMillis() + "");

        ATSModel atsModel = new ATSModel();
        atsModel.setFromId(122);
        atsModel.setToId(16);
        atsModel.setFlag("start");
        atsModel.setAsrAudioFormat(AudioFormatEnum.PCM.getValue());
        atsModel.setTtsAudioFormat(AudioFormatEnum.WAV.getValue());
        dto.setData(atsModel);
        String start = JSONObject.toJSONString(dto);
        System.out.println("start" + start);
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
                BaseModel baseModel = JSON.parseObject(text, BaseModel.class);
                if (baseModel.getCode() != 200) return;
                JSONObject jsonObject = JSON.parseObject(baseModel.getData().toString());
                if (jsonObject.getString("step").equals("trans_asr") && jsonObject.getString("flag").equals("end")) {
                    log.info("下发拾音"+JSON.toJSONString(baseModel));
                }
                if (jsonObject.getString("step").equals("trans_tt")) {
                    log.info("下发文本转换"+JSON.toJSONString(baseModel));
                }
                if (jsonObject.getString("step").equals("trans_tts")) {
                    TTSModel ttsModel = JSON.parseObject(baseModel.getData().toString(), TTSModel.class);
                    switch (ttsModel.getFlag()) {
                        case "start": {
                            log.info("音频传输开始:{}", text);
                            return;
                        }
                        case "doing": {
                            log.info("音频传输中"+JSONObject.toJSONString(baseModel));
                            byte[] bytes = Byte2StringUtil.hexStringToByteArray(ttsModel.getData());
                            byteArrayOutputStream.write(bytes);
                            return;
                        }
                        case "end": {
                            log.info("音频传输结束");
                            System.out.println("音频传输结束"+JSONObject.toJSONString(baseModel));
                            FileUtil.bytes2File(byteArrayOutputStream.toByteArray(), "/Users/x-tan/Desktop/11.wav");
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
        WebSocket webSocket = OkUtil.instance("ws://testhktransws.yunjivip.cn?deviceTag=862515545606669&sdkVersion=v3").initWs(listener);
        webSocket.send(JSON.toJSONString(dto));
        FileInputStream fileInputStream = new FileInputStream("/Users/apple/Desktop/20200905114352.pcm");
        byte[] bytes = new byte[1024];
        try {
            while (-1 != fileInputStream.read(bytes)) {
                atsModel.setFlag("doing");
                atsModel.setData(Byte2StringUtil.byteArrayToHexString(bytes));
                dto.setData(atsModel);
                webSocket.send(JSON.toJSONString(dto));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        atsModel.setFlag("end");
        atsModel.setData(null);
        System.out.println("end"+JSON.toJSONString(atsModel));
        dto.setData(JSON.toJSONString(atsModel));
        webSocket.send(JSONObject.toJSONString(dto));
    }
}

