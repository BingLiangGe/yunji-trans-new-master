package test.wangyou;

import acheng1314.cn.util.SnowFlake;
import acheng1314.cn.util.okhttp.HttpMethod;
import acheng1314.cn.util.okhttp.OkUtil;
import cn.acheng1314.opus.OpusService;
import cn.acheng1314.opus.loader.NativeLoader;
import cn.acheng1314.trans.dto.ws.v5.ASRControlDTO;
import cn.acheng1314.trans.dto.ws.v5.ATControlDTO;
import cn.acheng1314.trans.dto.ws.v5.ATSControlDTO;
import cn.acheng1314.trans.enums.ActionEnum;
import cn.acheng1314.wangyou.utils.WYMobileUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import okhttp3.Response;
import okhttp3.WebSocket;
import okhttp3.WebSocketListener;
import okio.ByteString;

import java.nio.ByteBuffer;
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
public class WebSocket_Opus_ATS_TestV5 {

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
        new NativeLoader();
        OpusService opusService = new OpusService();
        opusService.init();
        WebSocket webSocket = OkUtil.instance("ws://localhost:7999?deviceTag=30&sdkVersion=v5&binary=true&wyToken=wmjRm2ZyviOjsKiMJtE-UPk3a4EdwH2OVYBpYfwqmUf-9SumygS3EXBqWwO-nk9thvHFes2eqIQ3BAXZYb3DdA&imei=862561039852478").method(HttpMethod.WS).initWs(listener);
        Thread.sleep(5000);
        ATSControlDTO dto = new ATSControlDTO();
        dto.setFlag("start");
        dto.setFrom(122);
        dto.setTo(26);
        dto.setAction(ActionEnum.ats.name());
        dto.setDc(true);
        dto.setSeq(SnowFlake.nextId() + "");
        dto.setAsrFormat("opus");
        System.out.println(JSON.toJSONString(dto));
        webSocket.send(dto.toJSONString());
        try {
            Path path = Paths.get("/Users/x-tan/Desktop/file/test.pcm");
            byte[] audioBytes = Files.readAllBytes(path);
            int filePos = 0;
            while (filePos < audioBytes.length) {
                int copyLength = Math.min(audioBytes.length - filePos, 320);
                byte[] audio = Arrays.copyOfRange(audioBytes, filePos, filePos + copyLength);
                byte[] encode = opusService.encode(dto.getSeq(), audio);
                filePos += copyLength;
                webSocket.send(ByteString.of(ByteBuffer.wrap(encode)));
                Thread.sleep(10);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        dto.setFlag("end");
        dto.setData(null);
        log.info("end");
        webSocket.send(JSONObject.toJSONString(dto));
        opusService.destroy();
    }
}

