package cn.acheng1314.youdao.service.impl;

import acheng1314.cn.util.okhttp.HttpMethod;
import acheng1314.cn.util.okhttp.OkUtil;
import acheng1314.cn.model.StnResultEvent;
import acheng1314.cn.enums.StnStatusEnum;
import cn.acheng1314.youdao.model.YouDaoWsListenerWrapper;
import cn.acheng1314.youdao.service.IWebSocketService;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import okhttp3.Response;
import okhttp3.WebSocket;
import okhttp3.WebSocketListener;
import okio.ByteString;
import org.springframework.stereotype.Service;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Map;
import java.util.Observable;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Service
public class WebSocketServiceImpl extends Observable implements IWebSocketService {

    private final Map<String, WebSocket> connectMap = new ConcurrentHashMap<>();

    // 最大连接数
    private static final int maxConnection = 10;
    // 最大等待毫秒数
    private static final int maxWaitTimeout = 12000;

    @SneakyThrows
    @Override
    public synchronized Boolean createWs(String tag, String host, String appKey, String appSecret, String from, String to) {
        String nonce = UUID.randomUUID().toString();
        String curtime = String.valueOf(System.currentTimeMillis() / 1000);
        String signStr = appKey + nonce + curtime + appSecret;
        String sign = encrypt(signStr, null);

        if (connectMap.size() >= maxConnection) {
            return Boolean.FALSE;
        }

        //如果已有链接，则强制关闭
        if (null != connectMap.get(tag)) {
            WebSocket webSocket = connectMap.get(tag);
            end(tag);
            remove(tag);
        }

        WebSocket webSocket = OkUtil.instance(host)
                .method(HttpMethod.WS)
                .params("appKey", appKey)
                .params("salt", nonce)
                .params("curtime", curtime)
                .params("sign", sign)
                .params("version", "v1")
                .params("channel", 1)
                .params("format", "wav")
                .params("signType", "v4")
                .params("rate", 16000)
                .params("from", from)
                .params("to", to)
                .params("transPattern", "stream")
                .initWs(new YouDaoWsListenerWrapper(tag, this));
        if (null != webSocket) {
            connectMap.put(tag, webSocket);
            log.info("翻译服务 -> 创建长链接成功！当前客户数：{}", connectMap.size());
            return Boolean.TRUE;
        }
        log.info("翻译服务 -> 创建长链接失败！");
        return Boolean.FALSE;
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

    @SneakyThrows
    @Override
    public void sendBinary(String tag, byte[] bytes) {
        WebSocket webSocket = connectMap.get(tag);
        if (null == webSocket) {
            throw new Exception("OkHttpWebsocket -> 发送二进制数据失败，未找到对应socket链接");
        }
        if (Boolean.FALSE.equals(webSocket.send(ByteString.of(bytes)))) {
            connectMap.remove(tag);
            throw new Exception("OkHttpWebsocket -> 发送二进制数据失败，链接无效");
        }
    }

    @Override
    public void remove(String tag) {
        close(tag);
    }

    @SneakyThrows
    public void sendText(String tag, String text) {
        WebSocket webSocket = connectMap.get(tag);
        if (null == webSocket) {
            throw new Exception("OkHttpWebsocket -> 发送文本数据失败，未找到对应socket链接");
        }
        if (Boolean.FALSE.equals(webSocket.send(text))) {
            connectMap.remove(tag);
            throw new Exception("OkHttpWebsocket -> 发送二进制数据失败，链接无效");
        }
    }

    @Override
    public void end(String tag) {
        sendText(tag, "{\"end\": \"true\"}");
        //是否需要快速关闭webSocket客户端？
    }

    private synchronized void close(String tag) {
        WebSocket webSocket = connectMap.get(tag);
        if (null != webSocket) {
            if (webSocket.close(1001, "close")) {
                webSocket.cancel();
                connectMap.remove(tag);
            }
        }
    }

    @Override
    public void notifyTrans(String tag, Boolean partial, int segId, String source, String aim, StnStatusEnum statusEnum) {
        StnResultEvent event = new StnResultEvent();
        event.setAim(aim);
        event.setSource(source);
        event.setTag(tag);
        event.setStatus(statusEnum);
        event.setSegId(segId);
        event.setPartial(partial);
        setChanged();
        notifyObservers(event);
    }


    public static void main(String[] args) {
        WebSocket webSocket = OkUtil.instance("ws://testhktransws.yunjivip.cn")
                .method(HttpMethod.WS)
                .params("deviceTag", "862515545606669")
                .params("sdkVersion", "v2")
                .params("isCompress", Boolean.TRUE)
                .params("isEncrypt", Boolean.FALSE)
                .params("ttsGender", "MAN")
                .initWs(new WebSocketListener() {
                    @Override
                    public void onOpen(WebSocket webSocket, Response response) {
                        super.onOpen(webSocket, response);
                    }

                    @Override
                    public void onMessage(WebSocket webSocket, String text) {
                        super.onMessage(webSocket, text);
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
                });
    }
}
