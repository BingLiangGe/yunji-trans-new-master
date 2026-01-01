package test;

import acheng1314.cn.util.AesUtils;
import acheng1314.cn.util.SnowFlake;
import acheng1314.cn.util.okhttp.HttpMethod;
import acheng1314.cn.util.okhttp.OkUtil;
import be.tarsos.dsp.SilenceDetector;
import be.tarsos.dsp.io.TarsosDSPAudioFloatConverter;
import be.tarsos.dsp.io.TarsosDSPAudioFormat;
import cn.acheng1314.trans.components.BinaryCoder;
import com.alibaba.fastjson.JSONObject;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import okhttp3.Response;
import okhttp3.WebSocket;
import okhttp3.WebSocketListener;
import okio.ByteString;
import org.jetbrains.annotations.NotNull;

import java.nio.ByteBuffer;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

@Slf4j
public class EngineeJHTest {
    static volatile boolean openFlag = false;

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

    private static WebSocket open() {
        //?isLast=0
        WebSocket webSocket = OkUtil.instance("ws://test-cn-transws.yunjivip.cn?imei=15616002280&sdkType=mobile&mode=direct&binary=true&vs=v1.0.0&sign=" + getSign())
//        WebSocket webSocket = OkUtil.instance("ws://localhost:7999?imei=15616002280&sdkType=mobile&mode=direct&binary=true&vs=v1.0.0&sign=" + getSign())
//        WebSocket webSocket = OkUtil.instance("ws://cn.rtrans.yunjivip.cn/wy/?imei=862561039852478&sdkType=mobile")
                //.header("authentication", "eyJhbGciOiJIUzI1NiJ9.eyJleHAiOjE2MTg5MDQxOTd9.08ShoCpMyQxM6wsidXOqTQPtteko6QNsxq64NEgYQo8")
                .method(HttpMethod.WS)
                .initWs(new WebSocketListener() {
                    @Override
                    public void onOpen(@NotNull WebSocket webSocket, @NotNull Response response) {
                        super.onOpen(webSocket, response);
                        log.info("链接成功 - start");
                        openFlag = true;
                    }

                    @Override
                    public void onMessage(@NotNull WebSocket webSocket, @NotNull String text) {
                        log.info(text);
                        super.onMessage(webSocket, text);
                    }
                });
        while (!openFlag) {
        }
        return webSocket;
    }

//    public static void main(String[] args) {
//        System.out.println("ws://test-cn-transws.yunjivip.cn?imei=15616002280&sdkType=mobile&mode=direct&binary=true&vs=v1.0.0&sign=" + getSign());
//    }

    @SneakyThrows
    public static void main(String[] args) {
        ConcurrentHashMap<WebSocket, String> webSockets = new ConcurrentHashMap<>();
        for (int i = 0; i < 1; i++) webSockets.put(open(), "");
        Thread.sleep(2000);
        start(webSockets);
        EngineeCore engineeCore = new EngineeCore("/Users/x-tan/Desktop/test.wav");
        engineeCore.startRecognize();
        BinaryCoder binaryCoder = new BinaryCoder();
        Executors.newSingleThreadScheduledExecutor().scheduleAtFixedRate(() -> {
            byte[] poll = engineeCore.queue.poll();// 320 byte pcm
            if (null == poll) return;
            //检测静音 发送end与切换新seq继续start
            if (isSilence(poll)) {
                end(webSockets);
                start(webSockets);
            }
            //转换为opus音频上送
            webSockets.forEach((ws, seq) -> new Thread(() -> ws.send(ByteString.of(ByteBuffer.wrap(binaryCoder.encode(4, seq, poll))))).start());
        }, 0, 10, TimeUnit.MILLISECONDS); // 定时10毫秒发送320帧录音音频数据
        System.out.println("输入任意字符退出");
        Scanner scanner = new Scanner(System.in);
        if (scanner.next().length() > 0) {
            engineeCore.stop();
        }
        end(webSockets);
        while (true) {
        }
    }

    static Long startTime;
    static Long currentTime;
    static int frameTime = 10;
    private static final SilenceDetector audioProcessor = new SilenceDetector();
    private static final TarsosDSPAudioFormat tdspFormat = new TarsosDSPAudioFormat(16000F, 16, 1, true, false);
    private static final TarsosDSPAudioFloatConverter audioFloatConverter = TarsosDSPAudioFloatConverter.getConverter(tdspFormat);

    /**
     * 静音检测
     */
    private static boolean isSilence(byte[] bytes) {
        if (null == startTime) {
            currentTime = System.currentTimeMillis();
            startTime = currentTime;
        } else currentTime = currentTime + frameTime;
        // 去检验静音
        float[] voiceFloatArr = audioFloatConverter.toFloatArray(bytes.clone(), new float[bytes.length / 160]);
        if (audioProcessor.isSilence(voiceFloatArr) && currentTime - startTime >= 5000) {
            currentTime = null;
            startTime = null;
            return true;
        }
        return false;
    }

    private static void start(ConcurrentHashMap<WebSocket, String> webSockets) {
        //添加seq标识
        List<String> seqs = seqs(webSockets.size());
        int index = 0;
        for (WebSocket webSocket : webSockets.keySet()) {
            webSockets.put(webSocket, seqs.get(index));
            index++;
        }
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("action", "RASR");
        jsonObject.put("flag", "start");
        jsonObject.put("format", "pcm");
//        jsonObject.put("format", "opus_native");
        jsonObject.put("from", "122");
        jsonObject.put("to", "26");
        jsonObject.put("binary", true);
        webSockets.forEach((key, value) -> {
            jsonObject.put("seq", value);
            key.send(jsonObject.toJSONString());
        });
    }

    private static List<String> seqs(int count) {
        HashSet<String> seqs = new HashSet<>();
        while (seqs.size() != count) seqs.add(SnowFlake.nextStrId() + new Random().nextInt(100000));
        return new ArrayList<>(seqs);
    }


    private static void end(ConcurrentHashMap<WebSocket, String> webSockets) {
        JSONObject end = new JSONObject();
        end.put("action", "RASR");
        end.put("flag", "end");
        end.put("format", "pcm");
//        end.put("format", "pcm");
        webSockets.forEach((key, value) -> {
            end.put("seq", value);
            key.send(end.toJSONString());
        });
    }
}

