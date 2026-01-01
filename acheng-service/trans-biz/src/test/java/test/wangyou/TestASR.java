package test.wangyou;

import acheng1314.cn.util.SnowFlake;
import acheng1314.cn.util.okhttp.HttpMethod;
import acheng1314.cn.util.okhttp.OkUtil;
import cn.acheng1314.natives.components.NativeLoader;
import cn.acheng1314.opus.OpusFactory;
import cn.acheng1314.opus.OpusNative;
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

import java.io.FileInputStream;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicInteger;

@Slf4j
public class TestASR {

    /**
     * 结果成功数
     */
    private static final AtomicInteger successCount = new AtomicInteger(0);

    /**
     * ws连接成功数
     */
    private static final AtomicInteger connectionCount = new AtomicInteger(0);


    /**
     * 多少路ws并发跑
     */
    private static final String[] activeTags = {
            "862515545606669",
            "1",
            "23",
            "24",
            "25",
            "26",
            "27",
            "28",
            "29",
            "30",
            "31",
            "32",
            "33",
            "34",
            "35",
            "36",
            "56",
            "60",
            "112041805000785",
            "112041805000770",
            "0123456789A00002",
            "0123456789A00001",
            "0123456789A00005",
            "202004136000002",
            "0123456789A00009"
    };


    /**
     * 初始化多个ws连接
     *
     * @return
     */
    private static List<WebSocket> initWs() {
        List<WebSocket> list = new ArrayList<>();
        for (int i = 0; i < activeTags.length; i++) {
            WebSocket webSocket = OkUtil.instance("ws://localhost:7999?deviceTag=" + activeTags[i] + "&sdkVersion=v5&binary=true&wyToken=wmjRm2ZyviOjsKiMJtE-UPk3a4EdwH2OVYBpYfwqmUf-9SumygS3EXBqWwO-nk9thvHFes2eqIQ3BAXZYb3DdA&imei=862561039852478").method(HttpMethod.WS).initWs(
                    new WebSocketListener() {
                        @Override
                        public void onOpen(WebSocket webSocket, Response response) {
                            super.onOpen(webSocket, response);
                            log.info("当前连接数:{}", connectionCount.incrementAndGet());
                        }

                        @Override
                        public void onMessage(WebSocket webSocket, String text) {
                            JSONObject json = JSON.parseObject(text);
                            if (200 == json.getInteger("code")) {
                                log.info("成功:{}", successCount.incrementAndGet());
                            }
                            log.info(text);
                            super.onMessage(webSocket, text);
                        }
                    }
            );
            list.add(webSocket);
        }
        return list;
    }

    /**
     * 封装请求
     *
     * @param seq
     * @param flag
     * @return
     */
    private static ASRControlDTO initRequest(String seq, String flag) {
        ASRControlDTO dto = new ASRControlDTO();
        dto.setFlag(flag);
        dto.setFrom(122);
        dto.setAction(ActionEnum.asr.name());
        dto.setDc(false);
        dto.setSeq(seq);
        dto.setFormat("opus");
        return dto;
    }

    /**
     * 初始化doing请求数据链表
     *
     * @param path
     * @return
     */
    @SneakyThrows
    private static List<byte[]> doingBytes(int tmpLength, String path) {
        List<byte[]> bytesList = new LinkedList<>();
        byte[] tmp = new byte[tmpLength];
        FileInputStream inputStream = new FileInputStream(path);
        while (-1 != inputStream.read(tmp)) {
            // 复制实例，保证容器内部的每个bytes内存指向是不同的
            byte[] bytes = new byte[tmpLength];
            if (tmp.length >= 0) System.arraycopy(tmp, 0, bytes, 0, tmp.length);
            bytesList.add(bytes);
        }
        inputStream.close();
        return bytesList;
    }

    /**
     * PCM转OPUS
     *
     * @param pcmBytesList
     * @return
     */
    private static List<byte[]> pcmToOpusConvert(List<byte[]> pcmBytesList) {
        //        try {
//            NativeLoader.loader("natives");
//        } catch (IOException e) {
//            e.printStackTrace();
//        } catch (ClassNotFoundException e) {
//            e.printStackTrace();
//        }
//        OpusCodec codec = OpusCodec.newBuilder()
//                .withBitrate(16000)
//                .withChannels(1)
//                .withFrameSize(160)
//                .withMaxFrameSize(160 * 2)
//                .withMaxPacketSize(960)
//                .withSampleRate(16000)
//                .build();

        // OPUS
        new NativeLoader();
        OpusNative opusNative = new OpusNative();
        OpusFactory aDefault = OpusFactory.getDefault();
        opusNative.initParam(aDefault);
        opusNative.encoderInit("1");

        List<byte[]> encodes = new LinkedList<>();
        pcmBytesList.forEach(bytes -> encodes.add(opusNative.encode("1", bytes, 160)));
        opusNative.encoderRelease("1");
        return encodes;
    }

    /**
     * 发送ws请求
     *
     * @param startCountDownLatch
     * @param webSocket
     * @param bytesList
     */
    @SneakyThrows
    private static void send(CountDownLatch startCountDownLatch, WebSocket webSocket, List<byte[]> bytesList) {
        startCountDownLatch.await();
        String seq = SnowFlake.nextStrId();
        webSocket.send(initRequest(seq, "start").toJSONString());
        for (byte[] bytes : bytesList) {
            webSocket.send(ByteString.of(ByteBuffer.wrap(bytes)));
            Thread.sleep(10);
        }
        webSocket.send(initRequest(seq, "end").toJSONString());
    }

    /**
     * 并发测试ws
     *
     * @param webSockets
     * @param bytesList
     */
    private static void testAsr(List<WebSocket> webSockets, List<byte[]> bytesList) {
        CountDownLatch startCountDownLatch = new CountDownLatch(1);
        webSockets.forEach(webSocket -> new Thread(() -> send(startCountDownLatch, webSocket, bytesList)).start());
        startCountDownLatch.countDown();
    }

    public static void main(String[] args) {
        //初始化多路连接
        List<WebSocket> webSockets = initWs();
        //等待所有连接完成
        while (activeTags.length != connectionCount.get()) ;
        log.info("-----connection init success-----");
        List<byte[]> bytesList = doingBytes(320, "/Users/x-tan/Desktop/file/test.pcm");
//        // PCM音频转换为OPUS音频
        List<byte[]> opusBytesList = pcmToOpusConvert(bytesList);
        log.info("-----pcm to opus success-----");
        testAsr(webSockets, opusBytesList);
    }
}