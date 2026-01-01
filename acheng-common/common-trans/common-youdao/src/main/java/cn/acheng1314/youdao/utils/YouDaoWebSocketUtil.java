package cn.acheng1314.youdao.utils;

import acheng1314.cn.util.Byte2StringUtil;
import acheng1314.cn.util.okhttp.HttpMethod;
import acheng1314.cn.util.okhttp.OkUtil;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import okhttp3.Response;
import okhttp3.WebSocket;
import okhttp3.WebSocketListener;
import okio.ByteString;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
public class YouDaoWebSocketUtil {

    private final Map<String, WebSocket> connectMap = new ConcurrentHashMap<>();

    // 最大连接数
    private static final int maxConnection = 10;
    // 最大等待毫秒数
    private static final int maxWaitTimeout = 12000;

    private YouDaoWebSocketUtil() {
    }

    private static class SingletonHolder {
        private static final YouDaoWebSocketUtil INSTANCE = new YouDaoWebSocketUtil();
    }

    public static YouDaoWebSocketUtil getInstance() {
        return SingletonHolder.INSTANCE;
    }


    /**
     * 创建一个指定唯一tag的webSocket
     *
     * @param tag
     * @param host
     * @param requestMap
     * @param listener
     * @return
     */
    public synchronized Boolean createWs(String tag, String host, Map<String, String> requestMap, WebSocketListener listener) {
        if (null != connectMap.get(tag) || connectMap.size() >= maxConnection) {
            return Boolean.FALSE;
        }
        WebSocket webSocket = OkUtil.instance(host)
                .method(HttpMethod.WS)
                //.headers(headerMap)
                .params(new HashMap<>(requestMap))
                .initWs(listener);
        if (null != webSocket) {
            connectMap.put(tag, webSocket);
            return Boolean.TRUE;
        }
        return Boolean.FALSE;
    }

    @SneakyThrows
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

    /**
     * 是否存在该连接
     *
     * @param tag
     * @return
     */
    public Boolean existTag(String tag) {
        return connectMap.containsKey(tag);
    }

    public synchronized void close(String tag) {
        WebSocket webSocket = connectMap.get(tag);
        if (null != webSocket) {
            webSocket.close(1001, "close");
            connectMap.remove(tag);
        }
    }

    public static void main(String[] args) {
        WebSocket webSocket = OkUtil.instance("ws://wshk.yunjivip.cn")
                .method(HttpMethod.WS)
                .params("deviceTag", "AA990012")
                .params("sdkVersion", "AA990012")
                .initWs(new WebSocketListener() {
                    @Override
                    public void onOpen(WebSocket webSocket, Response response) {
                        log.info("开启链接成功：{}", response.toString());
                        super.onOpen(webSocket, response);
                    }

                    @Override
                    public void onMessage(WebSocket webSocket, String text) {
                        log.info("收到text消息：{}", text);
                        super.onMessage(webSocket, text);
                    }

                    @Override
                    public void onMessage(WebSocket webSocket, ByteString bytes) {
                        log.info("收到bytes消息：{}", Byte2StringUtil.byteArrayToHexString(bytes.toByteArray()));
                        super.onMessage(webSocket, bytes);
                    }

                    @Override
                    public void onClosing(WebSocket webSocket, int code, String reason) {
                        log.info("关闭中：{}", reason);
                        super.onClosing(webSocket, code, reason);
                    }

                    @Override
                    public void onClosed(WebSocket webSocket, int code, String reason) {
                        log.info("关闭完成：{}", reason);
                        super.onClosed(webSocket, code, reason);
                        System.exit(0);
                    }

                    @Override
                    public void onFailure(WebSocket webSocket, Throwable t, Response response) {
                        log.info("链接失败：{}", response.toString(), t);
                        super.onFailure(webSocket, t, response);
                    }
                });

        webSocket.send("{\"action\":\"tt\",\"code\":200,\"data\":{\"data\":\"မင်္ဂလာပါ\",\"fromId\":122,\"toId\":153},\"isEncrypt\":false,\"method\":\"request\",\"seq\":\"1587960443936_202004100000008_1588065356223\"}");

        try {
            Thread.sleep(100L);
            webSocket.close(1001, "close");
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }


}
