package test.v5;

import acheng1314.cn.util.AesUtils;
import acheng1314.cn.util.Byte2StringUtil;
import acheng1314.cn.util.SnowFlake;
import acheng1314.cn.util.okhttp.HttpMethod;
import acheng1314.cn.util.okhttp.OkUtil;
import cn.acheng1314.trans.dto.ws.v5.ASRControlDTO;
import cn.acheng1314.trans.dto.ws.v5.ATSControlDTO;
import cn.acheng1314.trans.enums.ActionEnum;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import okhttp3.Response;
import okhttp3.WebSocket;
import okhttp3.WebSocketListener;
import okio.ByteString;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Date;

/**
 * @Title:
 * @Author: X-TAN
 * @Date: 2020/5/11 21:59
 * @Version: 1.0
 */
@Slf4j
public class WebSocketATSTestV5 {

    private static String getSign() {
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("code", "fOCIK");
//        jsonObject.put("imei", "862561039852478");
//        jsonObject.put("key", "FC08204D123SWSD12");
//        jsonObject.put("imei", "15616002280");
        jsonObject.put("appId", "2x2019ce");
        jsonObject.put("apiVersion", "v5");
//        jsonObject.put("tokenModel", tokenModel);
        jsonObject.put("time", new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()));
        System.out.println(jsonObject.toJSONString());
        String s = AesUtils.encryptCbcMode(jsonObject.toJSONString(), "J8dHweh73ve3MgxK", "SSNMxF2uSIR1rz2o");
        System.out.println(s);
        return s;
    }

    @SneakyThrows
    public static void main(String[] args) {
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
//        WebSocket webSocket = OkUtil.instance("ws://testhktransws.yunjivip.cn?deviceTag=862515545606669&sdkVersion=v5&type=win").initWs(listener);
        WebSocket webSocket = OkUtil.instance("ws://localhost:7999?deviceTag=30&sdkVersion=v5").method(HttpMethod.WS).initWs(listener);
//        WebSocket webSocket = OkUtil.instance("ws://wshk.yunjivip.cn?deviceTag=862515545606669&sdkVersion=v5").initWs(listener);
//        WebSocket webSocket = OkUtil.instance("ws://localhost:7999?sdkType=mobile&vs=v1.0.0&imei=15616002280&sign="+getSign()).method(HttpMethod.WS).initWs(listener);
        Thread.sleep(5000);
        ATSControlDTO dto = new ATSControlDTO();
        dto.setAction(ActionEnum.ats.name());
        dto.setFlag("start");
        dto.setFrom(122);
        dto.setTo(26);
        dto.setDc(Boolean.TRUE);
        dto.setSeq(SnowFlake.nextId() + "");
        dto.setAsrFormat("pcm");
        dto.setTtsFormat("mp3");
        System.out.println(dto);
//        dto.setReturnDataType("url");
        webSocket.send(dto.toJSONString());
        try {
            Path path = Paths.get("/Users/x-tan/Desktop/file/test.pcm");
            byte[] audioBytes = Files.readAllBytes(path);
            int filePos = 0;
            while (filePos < audioBytes.length) {
                int copyLength = Math.min(audioBytes.length - filePos, 1280);
                byte[] audio = Arrays.copyOfRange(audioBytes, filePos, filePos + copyLength);
                filePos += copyLength;
                dto.setData(Byte2StringUtil.byteArrayToHexString(audio));
                dto.setFlag("doing");
                webSocket.send(JSON.toJSONString(dto));
                Thread.sleep(20);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        dto.setFlag("end");
        dto.setData(null);
        log.info("end");
        webSocket.send(JSONObject.toJSONString(dto));
    }
}

