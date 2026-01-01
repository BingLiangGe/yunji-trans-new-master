package test.v5;

import acheng1314.cn.util.Byte2StringUtil;
import acheng1314.cn.util.SnowFlake;
import acheng1314.cn.util.okhttp.HttpMethod;
import acheng1314.cn.util.okhttp.OkUtil;
import cn.acheng1314.trans.dto.ws.v5.ASRControlDTO;
import cn.acheng1314.trans.dto.ws.v5.ATControlDTO;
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
import java.util.Arrays;

/**
 * @Title:
 * @Author: X-TAN
 * @Date: 2020/5/11 21:59
 * @Version: 1.0
 */
@Slf4j
public class WebSocketATTestV5 {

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
        //WebSocket webSocket = OkUtil.instance("ws://testhktransws.yunjivip.cn?deviceTag=862515545606669&sdkVersion=v5").initWs(listener);
        WebSocket webSocket = OkUtil.instance("ws://localhost:7999?deviceTag=30&sdkVersion=v5&type=win").method(HttpMethod.WS).initWs(listener);
//        WebSocket webSocket = OkUtil.instance("ws://wshk.yunjivip.cn?deviceTag=862515545606669&sdkVersion=v5").initWs(listener);
        ATControlDTO dto = new ATControlDTO();
        dto.setFlag("start");
        dto.setFrom(122);
        dto.setAction(ActionEnum.at.name());
        dto.setSeq(SnowFlake.nextId() + "");
        dto.setAsrFormat("pcm");
        dto.setTo(26);
        System.out.println(JSON.toJSONString(dto));
        webSocket.send(dto.toJSONString());

        try {
            Path path = Paths.get("/Users/apple/Desktop/音频/20200905114352.pcm");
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

