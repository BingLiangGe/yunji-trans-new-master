package test;

import acheng1314.cn.util.AesUtils;
import acheng1314.cn.util.Byte2StringUtil;
import acheng1314.cn.util.SnowFlake;
import acheng1314.cn.util.okhttp.HttpMethod;
import acheng1314.cn.util.okhttp.OkUtil;
import cn.acheng1314.trans.ats.model.AtsRequest;
import cn.acheng1314.trans.components.BinaryCoder;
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

import java.nio.ByteBuffer;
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
public class DirectATSTestV5 {

    private static String getSign() {
        JSONObject tokenModel = new JSONObject();
        tokenModel.put("height", 320);
        tokenModel.put("width", 240);
        tokenModel.put("android", 23);
        tokenModel.put("android_id", "302747a0af95a1b8");
        tokenModel.put("appPackage", "com.yunji.f02");
        tokenModel.put("appName", "F02");
        tokenModel.put("appVer", "186");

        JSONObject jsonObject = new JSONObject();
        jsonObject.put("code", "fOCIK");
        jsonObject.put("key", "FC08204D123SWSD12");
        jsonObject.put("appId", "2x2019ce");
        jsonObject.put("apiVersion", "v5");
        jsonObject.put("tokenModel", tokenModel);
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
//        WebSocket webSocket = OkUtil.instance("ws://test-cn-transws.yunjivip.cn?deviceTag=862515545606669&sdkVersion=v5&type=win").initWs(listener);
//        WebSocket webSocket = OkUtil.instance("ws://localhost:7999?deviceTag=30&sdkVersion=v5").method(HttpMethod.WS).initWs(listener);
//        WebSocket webSocket = OkUtil.instance("ws://wshk.yunjivip.cn?deviceTag=862515545606669&sdkVersion=v5").initWs(listener);
//        String url = "ws://test-cn-transws.yunjivip.cn?sdkType=device&vs=v1.0.0&binary=true&mode=direct&imei=862561039852478&sign="+getSign();
        String url = "ws://wshk.yunjivip.cn?imei=18500041492&mode=direct&vs=v1.0.0&binary=true&sdkType=tws&sign=ca4dbe96b21f2b59c7f5371c774a7f38a6aa86284cd45f8aa923051df9674a7d54c800f2e2ca87c5ca9afb39a204f7ebf5aa21f2f1773e5decbd120a26d13c4fbc83d03db790c6be769e397a1260bbad1560f4e4cd0413278456f03fc588b17bd42037e03475e12e488d4327c9d2225b9257e50c7e79dd5ddd33df5c502a62aa9159b85583c5de42f2d779ecf4b4eede47572a4745549e231c4d74701beed0982b0433744406cf6a93867bd5d31425c4c5a661f9c41efebf5216f8a1825fa963e3a104ab62c921a9814941f07b1fea553edd4e4554705938ed993e4f015c505ef0ca6cec8ab1c58a7378905a8d4ab9a56e91d402503fd5ce4d16fddaf19914efef4bf5ac16c4ca3d2fe8561ba0f2824b56adce3952903cee2a2cd5bb7035af1083d761a84e94ffc6e0ff65f3e29bda66af3b2243a37d215cae4e1df5e1d0d249b0cd6bb451c28490f426e7f2d73536b4de59c7e01b003cbe328c09a103a7b49c";
        System.out.println(url);
        WebSocket webSocket = OkUtil.instance(url).method(HttpMethod.WS).initWs(listener);

        Thread.sleep(2000);
        AtsRequest dto = new AtsRequest();
        dto.setAction(ActionEnum.ats.name());
        dto.setFlag("start");
        dto.setFrom(122);
        dto.setTo(26);
        dto.setDc(Boolean.FALSE);
        dto.setSeq(SnowFlake.nextId() + "");
        dto.setFormat("ogg_opus");
        System.out.println(dto);
        webSocket.send(JSON.toJSONString(dto));
        BinaryCoder binaryCoder = new BinaryCoder();
        try {
            Path path = Paths.get("/Users/x-tan/Desktop/YJ/file/test.ogg");
            byte[] audioBytes = Files.readAllBytes(path);
            int filePos = 0;
            while (filePos < audioBytes.length) {
                int copyLength = Math.min(audioBytes.length - filePos, 1280);
                byte[] audio = Arrays.copyOfRange(audioBytes, filePos, filePos + copyLength);
                filePos += copyLength;
                byte[] encode = binaryCoder.encode(3, dto.getSeq(), audio);
                webSocket.send(ByteString.of(ByteBuffer.wrap(encode)));
                Thread.sleep(40);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        dto.setFlag("end");
        log.info("end");
        webSocket.send(JSONObject.toJSONString(dto));
    }
}

