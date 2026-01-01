package cn.acheng1314.wangyou;

import acheng1314.cn.enums.AudioFormatEnum;
import acheng1314.cn.enums.AudioRateEnum;
import acheng1314.cn.util.SnowFlake;
import cn.acheng1314.wangyou.callback.WangYouAsrCallBack;
import cn.acheng1314.wangyou.callback.WangYouTtsCallBack;
import cn.acheng1314.wangyou.enums.ImeiEnum;
import cn.acheng1314.wangyou.enums.TransModeEnum;
import cn.acheng1314.wangyou.model.WYMobileAuthDevice;
import cn.acheng1314.wangyou.model.WangYouAsrDTO;
import cn.acheng1314.wangyou.model.WangYouTtsDTO;
import cn.acheng1314.wangyou.utils.WYMobileUtil;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.stream.Stream;

@Slf4j
public class TestMain {

    private static final String appId = "xo7yc6x";

    private static final String apiKey = "72334b64716a3453ab15965d73c25109";

    private static final String host = "http://47.244.168.160:8700/ws";

    private static final String tokenHost = "http://47.244.168.160:8802/requestToken";

    private static final WangYouWebSocketFactory factory = WangYouWebSocketFactory.instance();

    @SneakyThrows
    public static void main(String[] args) {
        factory.builder(apiKey, appId, host, tokenHost, 1);
        WYMobileAuthDevice authDevice = new WYMobileAuthDevice();
        authDevice.setImei(ImeiEnum.values()[0].getValue());
        authDevice.setAppPackage("com.magic.sdk");
        authDevice.setAndroid(23);
        authDevice.setWidth(240);
        authDevice.setHeight(320);
        authDevice.setAppVer("1.0");
        authDevice.setAppName("sdk_test");
        authDevice.setAndroid_id("c8e196142d1c6358");

        Thread.sleep(2000L);
        Stream.iterate(0, i -> i + 1).limit(1).parallel().forEach(i -> {
            String seqTag = String.valueOf(SnowFlake.nextId());
            authDevice.setSn(seqTag);
            try {
                //获取一个ws连接
                WangYouWebSocket webSocket = factory.getAsrWebSocket(seqTag);
                String requestToken = factory.createRequestToken(authDevice);
                webSocket.startAsr(seqTag, authDevice.getImei(), requestToken, "de-DE", null, AudioFormatEnum.OPUS_OGG, AudioRateEnum.RATE_16000, initAsrCallBack());
                Path path = Paths.get("/Users/apple/Desktop/音频/德语音频.pcm");
                byte[] audioBytes = Files.readAllBytes(path);

                int filePos = 0;
                while (filePos < audioBytes.length) {
                    int copyLength = Math.min(audioBytes.length - filePos, 80);
                    byte[] audio = Arrays.copyOfRange(audioBytes, filePos, filePos + copyLength);
                    filePos += copyLength;
                    try {
                        webSocket.sendAsr(audio);
                        Thread.sleep(10);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
                webSocket.endAsr();
                log.info("网优-> 测试网优发送asr结束!");
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
//        try {
//            log.info("网优-> 开始tts!");
//            String seqTag = String.valueOf(SnowFlake.nextId());
//            WangYouTTSWebSocket webSocket = factory.getTTsWebSocket(seqTag);
//            authDevice.setSn(seqTag);
//            String requestToken = WYMobileUtil.requestToken(authDevice, appId, tokenHost);
//            webSocket.tts(seqTag, authDevice.getImei(), requestToken, "小明胖死了，她没有旺仔牛奶！", "cmn-Hans-CN", null, initTtsCallBack());
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
    }

    /**
     * 创建回调
     *
     * @return
     */
    private static WangYouAsrCallBack initAsrCallBack() {
        return new WangYouAsrCallBack() {
            @Override
            public void asrCanDoing(String seqTag, String deviceToken) {

            }

            @Override
            public void asrResult(String seqTag, String imei, String deviceToken, String data, Boolean isEnd, Integer index) {
                try {
                    if (StringUtils.isNotBlank(imei)) {
                        data = WYMobileUtil.decodeData(imei, appId, data, deviceToken);
                    }
                    if (isEnd) {
                        log.info("打印结果内容为 ->{}", data);
                    }
                } catch (Exception e) {
                    log.error("asr返回结果出现错误 -> ", e);
                }
            }
            @Override
            public void asrError(String seq, String errorMsg) {

            }
        };
    }

    /**
     * 创建TTS回调
     *
     * @return
     */
    private static WangYouTtsCallBack initTtsCallBack() {
        return new WangYouTtsCallBack() {
            @Override
            public void ttsResult(String seqTag, String imei, String deviceToken, String data) {
                if (StringUtils.isNotBlank(imei)) {
                    try {
                        if (StringUtils.isNotBlank(imei)) {
                            data = WYMobileUtil.decodeData(imei, appId, data, deviceToken);
                            log.info("打印结果内容为 ->{}", data);
                        }
                    } catch (Exception e) {
                        log.error("tts返回结果出现错误 -> ", e);
                    }
                }
            }

            @Override
            public void ttsError(String seq, String errorMsg) {

            }
        };
    }
}
