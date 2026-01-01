package test.binary;

import acheng1314.cn.util.Pcm2Wav;
import acheng1314.cn.util.SnowFlake;
import acheng1314.cn.util.okhttp.HttpMethod;
import acheng1314.cn.util.okhttp.OkUtil;
import acheng1314.cn.util.okhttp.utils.FileUtil;
import cn.acheng1314.trans.components.BinaryCoder;
import cn.acheng1314.trans.dto.ws.v5.ASRControlDTO;
import cn.acheng1314.trans.enums.ActionEnum;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import okhttp3.Response;
import okhttp3.WebSocket;
import okhttp3.WebSocketListener;
import okio.ByteString;

import java.io.ByteArrayOutputStream;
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
public class WebSocketASRTestV5 {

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
        WebSocket webSocket = OkUtil.instance("ws://test-cn-transws.yunjivip.cn?imei=202004170302125&sign=cdfa242c0b1e5d82b1b9a4059c1fa313c274c40828f3b3366ed5783ba4111e27a0bfd36e22f14bcaa8162d3c3932b2f35af81f2bb1637b6f2242df5abc457bfa34259017e0a1258ca16ed70cf41027d52854c0a03fd75b40c04107aa00ab8aef&vs=v1.0.0&binary=true").method(HttpMethod.WS).initWs(listener);
        Thread.sleep(5000);
        ASRControlDTO dto = new ASRControlDTO();
        dto.setFlag("start");
        dto.setFrom(122);
        dto.setAction(ActionEnum.asr.name());
        dto.setSeq(SnowFlake.nextId() + "");
        dto.setFormat("pcm");
        dto.setDc(true);
        System.out.println(JSON.toJSONString(dto));
        webSocket.send(dto.toJSONString());
        BinaryCoder binaryCoder = new BinaryCoder();
        try {
            Path path = Paths.get("/Users/x-tan/Desktop/file/test.pcm");
            byte[] audioBytes = Files.readAllBytes(path);
            int filePos = 0;
            ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
            while (filePos < audioBytes.length) {
                int copyLength = Math.min(audioBytes.length - filePos, 1280);
                byte[] audio = Arrays.copyOfRange(audioBytes, filePos, filePos + copyLength);
                filePos += copyLength;
                byte[] encode = binaryCoder.encode(1, dto.getSeq(), audio);
                webSocket.send(ByteString.of(ByteBuffer.wrap(encode)));
                byteArrayOutputStream.write(binaryCoder.decode(encode).getBody());
                Thread.sleep(40);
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

