package cn.acheng1314.iflytek.socket;

import acheng1314.cn.enums.StnStatusEnum;
import acheng1314.cn.model.StnResultEvent;
import acheng1314.cn.util.okhttp.HttpMethod;
import acheng1314.cn.util.okhttp.OkUtil;
import cn.acheng1314.iflytek.util.EncryptUtil;
import com.alibaba.fastjson.JSON;
import com.google.common.cache.*;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import okhttp3.WebSocket;
import okio.ByteString;
import org.springframework.stereotype.Service;

import java.io.FileInputStream;
import java.util.Map;
import java.util.Observable;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
public class IflytekWebSocketServiceImpl extends Observable implements IflytekWebSocketService {

    private final LoadingCache<String, WebSocket> connectMap = CacheBuilder.newBuilder()
            .maximumSize(10)
            .expireAfterAccess(14, TimeUnit.SECONDS)
            .removalListener((RemovalListener<String, WebSocket>) notification -> {

            })
            .build(new CacheLoader<String, WebSocket>() {
                @Override
                public WebSocket load(String key) throws Exception {
                    return null;
                }
            });

    private final Map<String, CountDownLatch> countDownLatchMap = new ConcurrentHashMap<>();

    private final Map<String, Boolean> endMap = new ConcurrentHashMap<>();

    // 最大连接数
    private static final int maxConnection = 10;

    // 生成签名
    private static String sign(String appId, String secretKey, String ts) {
        try {
            return EncryptUtil.HmacSHA1Encrypt(EncryptUtil.MD5(appId + ts), secretKey);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return "";
    }

    @Override
    public CountDownLatch getCountDownLatch(String tag) {
        return countDownLatchMap.get(tag);
    }

    @Override
    public Boolean getEndFlag(String tag) {
        return endMap.get(tag);
    }

    @SneakyThrows
    @Override
    public synchronized Boolean createWs(String tag, String host, String appId, String secretKey) {
        long size = connectMap.size();
        log.info("当前转写的连接数：{}", size);
        if (size >= maxConnection) {

            return Boolean.FALSE;
        }

        //如果已有链接，则强制关闭
        if (null != connectMap.getIfPresent(tag)) {
            end(tag);
            remove(tag);
        }
        String ts = System.currentTimeMillis() / 1000 + "";
        WebSocket webSocket = OkUtil.instance(host)
                .method(HttpMethod.WS)
                .params("appid", appId)//讯飞开放平台应用ID
                .params("ts", ts)
                .params("signa", sign(appId, secretKey, ts))
                //.params("punc", "0")//标点过滤控制，默认返回标点，punc=0会过滤结果中的标点
                //.params("pd", "court")//垂直领域个性化参数: 法院: court 教育: edu 金融: finance 医疗: medical 科技: tech
                .initWs(new IflytekWsListenerWrapper(tag, this));
        if (null != webSocket) {
            connectMap.put(tag, webSocket);
            countDownLatchMap.put(tag, new CountDownLatch(1));
            //等待ws握手认证返回，如果返回成功，则不会移除connectMap的连接
            try {
                if (countDownLatchMap.get(tag).await(2, TimeUnit.SECONDS) && null !=connectMap.getIfPresent(tag)) {
                    log.info("翻译服务 -> 创建长链接成功！当前客户数：{}", connectMap.size());
                    countDownLatchMap.remove(tag);
                    return Boolean.TRUE;
                }
            } catch (Exception ignored) {
                log.info("翻译服务 -> 创建长链接失败");
                end(tag);
                connectMap.invalidate(tag);
            }
        }
        countDownLatchMap.remove(tag);
        log.info("翻译服务 -> 创建长链接失败！");
        return Boolean.FALSE;
    }

    @SneakyThrows
    @Override
    public void sendBinary(String tag, byte[] bytes) {
        WebSocket webSocket = connectMap.getIfPresent(tag);
        if (null == webSocket) {
            throw new Exception("OkHttpWebsocket -> 发送二进制数据失败，未找到对应socket链接");
        }
        if (Boolean.FALSE.equals(webSocket.send(ByteString.of(bytes)))) {
            connectMap.invalidate(tag);
            throw new Exception("OkHttpWebsocket -> 发送二进制数据失败，链接无效");
        }
    }

    @Override
    public void remove(String tag) {
        close(tag);
    }

    @SneakyThrows
    public void sendText(String tag, String text) {
        WebSocket webSocket = connectMap.getIfPresent(tag);
        if (null == webSocket) {
            throw new Exception("OkHttpWebsocket -> 发送文本数据失败，未找到对应socket链接");
        }
        if (Boolean.FALSE.equals(webSocket.send(ByteString.of(text.getBytes())))) {
            connectMap.invalidate(tag);
            throw new Exception("OkHttpWebsocket -> 发送二进制数据失败，链接无效");
        }
    }

    @Override
    public void end(String tag) {
        //是否需要快速关闭webSocket客户端？
        sendText(tag, "{\"end\": true}");
        endMap.put(tag, Boolean.TRUE);
    }

    private synchronized void close(String tag) {
        endMap.remove(tag);
        WebSocket webSocket = connectMap.getIfPresent(tag);
        if (null != webSocket) {
            if (webSocket.close(1001, "close")) {
                webSocket.cancel();
                connectMap.invalidate(tag);
            }
        }
    }

    @Override
    public void notifyTrans(String tag, int segId, String source, Boolean partial, StnStatusEnum statusEnum) {
        StnResultEvent event = new StnResultEvent();
        event.setSource(source);
        event.setTag(tag);
        event.setStatus(statusEnum);
        event.setSegId(segId);
        event.setPartial(partial);
        setChanged();
        log.info(JSON.toJSONString(event));
        notifyObservers(event);
    }

    @SneakyThrows
    public static void main(String[] args) {
        IflytekWebSocketService webSocketService = new IflytekWebSocketServiceImpl();
        String tag = UUID.randomUUID().toString();
        webSocketService.createWs(
                tag
                , "ws://xfasrws.yunjivip.cn/v1/ws"
                , "5b0a73df"
                , "d1738a0460b4eb09ba795f84bff98c74"
        );

        FileInputStream fileInputStream = new FileInputStream("/Users/x-tan/Desktop/test6m.pcm");
        int len;
        byte[] bytes = new byte[1280];
        while ((len = fileInputStream.read(bytes)) != -1) {
            webSocketService.sendBinary(tag, bytes);
            // 每隔40毫秒发送一次数据
            Thread.sleep(2);
        }
        webSocketService.end(tag);
        System.out.println("结束");
    }
}
