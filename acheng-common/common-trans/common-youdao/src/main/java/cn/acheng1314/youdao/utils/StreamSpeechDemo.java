package cn.acheng1314.youdao.utils;

import lombok.extern.slf4j.Slf4j;

import javax.websocket.ContainerProvider;
import javax.websocket.Session;
import javax.websocket.WebSocketContainer;
import java.io.FileInputStream;
import java.io.InputStream;
import java.net.URI;
import java.nio.ByteBuffer;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.UUID;

@Slf4j
public class StreamSpeechDemo {

    public Session session;

    public static void main(String[] args) throws Exception {

        String filePath = "/Users/cheng/Downloads/record5.opus.wav";
        String from = "enzh";
        String to = "en";
        String appKey = "2dd8e49576799825";
        String appSecret = "p93Z1jhAVEAUiQ3fTob4U5RMeVt7Y6RH";
        streamSpeech(appKey, appSecret, filePath, from, to);
    }

    protected void start(String uri) {
        WebSocketContainer container = ContainerProvider.getWebSocketContainer();

        try {
            session = container.connectToServer(Websocket.class, URI.create(uri));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void doAsrWebSocketClient(String filePath, String uri, Integer step) {
        log.info("开始实时翻译");
        StreamSpeechDemo streamSpeechDemoWebSocketClientApp = new StreamSpeechDemo();
        streamSpeechDemoWebSocketClientApp.start(uri);
        try {
            InputStream inputStream = new FileInputStream(filePath);
            int read = 0;
            byte[] bytes = new byte[step];
            while ((read = inputStream.read(bytes)) != -1) {
                log.info("有道实时识别，上送内容长度{}", bytes.length);
                streamSpeechDemoWebSocketClientApp.session.getBasicRemote().sendBinary(ByteBuffer.wrap(bytes));
                Thread.sleep(100);
            }
            byte[] closebytes = "{\"end\": \"true\"}".getBytes();
            streamSpeechDemoWebSocketClientApp.session.getBasicRemote().sendBinary(ByteBuffer.wrap(closebytes));

            log.info("有道实时识别{}", "end");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    private static void streamSpeech(String appKey, String appSecret, String filePath, String from, String to) throws NoSuchAlgorithmException {
        StreamSpeechDemo asrWebSocketClient = new StreamSpeechDemo();
        String nonce = UUID.randomUUID().toString();
        String curtime = String.valueOf(System.currentTimeMillis() / 1000);
        String signStr = appKey + nonce + curtime + appSecret;
        String sign = encrypt(signStr, null);

        String uri = "wss://openapi.youdao.com/stream_speech_trans?appKey=" + appKey + "&salt=" + nonce + "&curtime=" + curtime + "&sign=" + sign + "&version=v1&channel=1&format=wav&signType=v4&rate=16000&from=" + from + "&to=" + to + "&transPattern=stream";
        asrWebSocketClient.doAsrWebSocketClient(filePath, uri, 6400);
    }

    /**
     * 获取MessageDigest的加密结果
     *
     * @param strSrc
     * @param encName
     * @return
     * @throws NoSuchAlgorithmException
     */
    public static String encrypt(String strSrc, String encName) throws NoSuchAlgorithmException {
        byte[] bt = strSrc.getBytes();
        if (encName == null || "".equals(encName)) {
            encName = "SHA-256";
        }
        MessageDigest md = MessageDigest.getInstance(encName);
        md.update(bt);
        // to HexString
        return bytes2Hex(md.digest());
    }

    public static String bytes2Hex(byte[] bts) {
        StringBuilder des = new StringBuilder();
        String tmp;
        for (byte bt : bts) {
            tmp = (Integer.toHexString(bt & 0xFF));
            if (tmp.length() == 1) {
                des.append("0");
            }
            des.append(tmp);
        }
        return des.toString();
    }
}