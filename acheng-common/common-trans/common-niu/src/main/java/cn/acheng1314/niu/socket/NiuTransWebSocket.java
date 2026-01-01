package cn.acheng1314.niu.socket;

import acheng1314.cn.util.okhttp.OkUtil;
import cn.acheng1314.niu.model.NiuTTRequest;
import cn.acheng1314.niu.model.response.NiuTTResponse;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import okhttp3.Response;
import okhttp3.WebSocket;
import okhttp3.WebSocketListener;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

@Slf4j
public class NiuTransWebSocket {

    // webSocket
    private WebSocket webSocket;

    // webSocket地址
    private String host;

    //tag <-> send请求后上的锁
    private final ConcurrentHashMap<String, CountDownLatch> countDownLatchByTagMap = new ConcurrentHashMap<>();

    //tag <-> 返回message消息结果
    private final ConcurrentHashMap<String, NiuTTResponse> resultByTagMap = new ConcurrentHashMap<>();

    //无法空构造
    private NiuTransWebSocket() {
    }

    /**
     * 初始化webSocket连接
     *
     * @param host ws地址
     */
    protected NiuTransWebSocket(String host) {
        this.host = host;
        initWebSocket();
    }

    /**
     * 初始化锁,一条消息一个锁
     *
     * @param tag
     */
    private void initLock(String tag) {
        countDownLatchByTagMap.put(tag, new CountDownLatch(1));
    }

    /**
     * 释放资源
     *
     * @param tag 请求唯一标识
     */
    private void unLock(String tag) {
        countDownLatchByTagMap.remove(tag);
        resultByTagMap.remove(tag);
    }

    /**
     * 创建一个WS连接
     */
    private void initWebSocket() {
        webSocket = OkUtil.instance(host).initWs(new WebSocketListener() {
            @Override
            public void onOpen(WebSocket webSocket, Response response) {
                super.onOpen(webSocket, response);
            }

            @Override
            public void onMessage(WebSocket webSocket, String text) {
                super.onMessage(webSocket, text);
                convertResult(text);
            }

            @Override
            public void onClosed(WebSocket webSocket, int code, String reason) {
                super.onClosed(webSocket, code, reason);
                log.info("长连接关闭了！自动重连！");
                //自动重连
                initWebSocket();
                super.onClosed(webSocket, code, reason);
            }

            @Override
            public void onFailure(WebSocket webSocket, Throwable t, Response response) {
                super.onFailure(webSocket, t, response);
                log.info("长连接error了！自动重连！");
                //自动重连
                initWebSocket();
            }
        });
    }

    /**
     * 封装返回结果，并释放锁
     *
     * @param text
     */
    private void convertResult(String text) {
        JSONObject jsonObject = JSON.parseObject(text);
        NiuTTResponse response = NiuTTResponse.builder()
                .requestId(jsonObject.getString("tag"))
                .errorCode(jsonObject.getString("error_code"))
                .errorMsg(jsonObject.getString("error_msg"))
                .resultText(jsonObject.getString("tgt_text"))
                .build();
        resultByTagMap.put(response.getRequestId(), response);
        countDownLatchByTagMap.get(response.getRequestId()).countDown();
    }

    /**
     * 获取tag标识消息的响应结果
     *
     * @param tag 请求唯一标识
     * @return
     */
    private NiuTTResponse getResult(String tag) {
        try {
            if (countDownLatchByTagMap.get(tag).await(2, TimeUnit.SECONDS)) {
                return resultByTagMap.get(tag);
            }
        } catch (Exception e) {
            log.error("【小牛】[webSocket]获取TT翻译结果超时", e);
        } finally {
            unLock(tag);
        }
        return NiuTTResponse.builder().errorCode("FAIL").errorMsg("请求获取小牛翻译结果超时").build();
    }

    /**
     * 请求访问翻译
     *
     * @param request 请求文本翻译参数
     */
    public NiuTTResponse invoke(NiuTTRequest request) {
        try {
            //如果新传入的访问地址变更了，重新初始化这个webSocket
            if (!this.host.equals(request.getHost())) {
                this.host = request.getHost();
                initWebSocket();
            }
            //封装上送消息的参数
            String tag = request.getRequestId();
            Map<String, Object> map = new HashMap<>();
            map.put("apikey", request.getApiKey());
            map.put("from", request.getSourcesLanguageCode());
            map.put("to", request.getTargetLanguageCode());
            map.put("src_text", request.getText());
            map.put("tag", tag);
            webSocket.send(JSON.toJSONString(map));
            //给该消息上锁
            initLock(request.getRequestId());
            //等待返回消息，并且返回响应
            return getResult(tag);
        } catch (Exception e) {
            log.error("小牛websocket服务异常：", e);
        }
        return NiuTTResponse.builder().errorMsg("连接失败").requestId(request.getRequestId()).build();
    }
}
