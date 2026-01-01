package cn.acheng1314.trans.ats.iflytek;

import acheng1314.cn.util.okhttp.HttpMethod;
import acheng1314.cn.util.okhttp.OkUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import okhttp3.Response;
import okhttp3.WebSocket;
import okhttp3.WebSocketListener;
import okio.ByteString;
import org.jetbrains.annotations.NotNull;
import org.springframework.stereotype.Service;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.stream.Collectors;

/**
 * 科大讯飞websocket通讯类
 *
 * @author: X-TAN
 * @date: 2021-04-29 16:43
 */
@Slf4j
@Service
public class IflytekAsrWebSocket extends WebSocketListener {
    private final String wsPrefix = "ws://";

    private final String wssPrefix = "wss://";

    private String path = "/v2/iat";

    private WebSocket webSocket;

    private String appId;

    private String languageCode;

    private String seq;

    private AsrSendStatusEnum status;

    private final StringBuilder result = new StringBuilder();

    private final ConcurrentLinkedQueue<byte[]> byteQueue = new ConcurrentLinkedQueue<>();

    private AtomicBoolean isEnd = new AtomicBoolean(false);

    private IflytekAsrWebSocketSupplier webSocketSupplier;


    /**
     * 连接类初始化
     *
     * @param languageCode      语言code
     * @param property          科大讯飞参数
     * @param webSocketSupplier web管理提供者
     * @return
     */
    public static IflytekAsrWebSocket initWebSocket(String seq, String languageCode, IflytekProperty property, IflytekAsrWebSocketSupplier webSocketSupplier) {
        IflytekAsrWebSocket iflytekAsrWebSocket = new IflytekAsrWebSocket();
        iflytekAsrWebSocket.init(seq, languageCode, property, webSocketSupplier);
        return iflytekAsrWebSocket;
    }


    /**
     * 通过该方法创建一个websocket
     *
     * @param seq 唯一标识
     * @return
     */
    public void init(String seq, String languageCode, IflytekProperty property, IflytekAsrWebSocketSupplier webSocketSupplier) {
        SimpleDateFormat sdf = new SimpleDateFormat("EEE, dd MMM yyyy HH:mm:ss z", Locale.US);
        sdf.setTimeZone(TimeZone.getTimeZone("GMT"));
        String date = sdf.format(new Date());
        String host = property.getAsrUrl().contains(wsPrefix) ? property.getAsrUrl().replace(wsPrefix, "") : property.getAsrUrl().replace(wssPrefix, "");
        this.seq = seq;
        this.appId = property.getAppId();
        this.status = AsrSendStatusEnum.FIRST;
        this.languageCode = languageCode;
        this.webSocketSupplier = webSocketSupplier;
        this.webSocket = OkUtil.instance(property.getAsrUrl() + path)
                .params("host", host)
                .params("date", date)
                .params("authorization", sign(property.getAsrApiKey(), property.getAsrApiSecretKey(), host, date))
                .method(HttpMethod.WS)
                .initWs(this);
    }

    public void end() {
        isEnd.compareAndSet(false, true);
    }

    @SneakyThrows
    private void sendEnd() {
        JSONObject data = new JSONObject();
        data.put("status", AsrSendStatusEnum.END.getCode());
        data.put("audio", "");
        data.put("format", "audio/L16;rate=16000");
        data.put("encoding", "raw");
        JSONObject frame = new JSONObject();
        frame.put("data", data);
        webSocket.send(ByteString.of(frame.toString().getBytes(StandardCharsets.UTF_8)));
    }

    public void doing(byte[] bytes) {
        byteQueue.offer(bytes);
    }

    /**
     * 定时执行数据上送，保证数据上送的完整性。
     * 等数据发送完成之后才去判断是否接收到了end，
     * 如果接收到了end并且加锁发送end消息给科大讯飞成功
     */
    public void scheduled() {
        if (byteQueue.size() > 0) {
            send(byteQueue.poll());
            return;
        }
        if (isEnd.get() && isEnd.compareAndSet(true, false)) {
            sendEnd();
        }
    }


    /**
     * 推送流消息
     *
     * @return
     */
    private void send(byte[] bytes) {
        //连接成功，开始发送数据
        try {

            switch (status) {
                case FIRST: {
                    JSONObject frame = new JSONObject();
                    JSONObject business = new JSONObject(); //第一帧必须发送
                    JSONObject common = new JSONObject();//第一帧必须发送
                    JSONObject data = new JSONObject(); //每一帧都要发送
                    // 填充common
                    common.put("app_id", appId);
                    //填充business
                    business.put("language", languageCode);
                    business.put("domain", "iat");
                    business.put("vad_eos", 60000);
                    business.put("accent", "mandarin");//中文方言请在控制台添加试用，添加后即展示相应参数值
                    //business.put("dwa", "wpgs");//动态修正(若未授权不生效，在控制台可免费开通)
                    //business.put("nunum", 0);
                    //business.put("ptt", 0);//标点符号
                    //business.put("rlang", "zh-hk"); // zh-cn :简体中文（默认值）zh-hk :繁体香港(若未授权不生效，在控制台可免费开通)
                    //business.put("vinfo", 1);
                    //business.put("nbest", 5);// 句子多候选(若未授权不生效，在控制台可免费开通)
                    //business.put("wbest", 3);// 词级多候选(若未授权不生效，在控制台可免费开通)
                    //填充data
                    data.put("status", AsrSendStatusEnum.FIRST.getCode());
                    data.put("format", "audio/L16;rate=16000");
                    data.put("encoding", "raw");
                    data.put("audio", Base64.getEncoder().encodeToString(bytes));
                    //填充frame
                    frame.put("common", common);
                    frame.put("business", business);
                    frame.put("data", data);
                    status = AsrSendStatusEnum.MID;
                    webSocket.send(ByteString.of(frame.toString().getBytes(StandardCharsets.UTF_8)));
                    break;
                }
                case MID: {
                    JSONObject frame = new JSONObject();
                    JSONObject data = new JSONObject();
                    data.put("status", AsrSendStatusEnum.MID.getCode());
                    data.put("format", "audio/L16;rate=16000");
                    data.put("encoding", "raw");
                    data.put("audio", Base64.getEncoder().encodeToString(bytes));
                    frame.put("data", data);
                    webSocket.send(ByteString.of(frame.toString().getBytes(StandardCharsets.UTF_8)));
                    break;
                }
                default: {
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * 组装返回结果
     *
     * @param dataResult
     * @return
     */
    private List<String> getTextList(JSONObject dataResult) {
        JSONArray ws = dataResult.getJSONArray("ws");
        return ws.stream()
                .map(item -> (JSONObject) item)
                .map(item -> item.getJSONArray("cw").get(0))
                .map(item -> (JSONObject) item)
                .map(item -> item.getString("w"))
                .collect(Collectors.toList());
    }

    /**
     * 强制关闭连接
     */
    public void close() {
        if (null != webSocket) {
            if (webSocket.close(1001, "close")) {
                webSocket.cancel();
            }
            log.info("科大讯飞 -> 关闭连接");
        }
    }

    @Override
    public void onMessage(@NotNull WebSocket webSocket, @NotNull String text) {
        JSONObject resultJson = JSON.parseObject(text);
        if (0 != resultJson.getInteger("code")) {
            log.info("科大讯飞[ASR]识别 -> 失败，返回消息为：{}", resultJson.getString("message"));
            close();
        }
        JSONObject dataResult = resultJson.getJSONObject("data").getJSONObject("result");
        List<String> resultList = getTextList(dataResult);
        if (!CollectionUtils.isEmpty(resultList)) {
            Iterator<String> iterator = resultList.iterator();
            while (iterator.hasNext()) {
                result.append(iterator.next());
                IflytekAsrResult asrResultEntity = new IflytekAsrResult();
                asrResultEntity.setTag(seq);
                asrResultEntity.setSegId(dataResult.getInteger("sn"));
                asrResultEntity.setType(dataResult.getBoolean("ls") && !iterator.hasNext());
                asrResultEntity.setText(result.toString());
                webSocketSupplier.notify(asrResultEntity);
            }
        }
        super.onMessage(webSocket, text);
    }


    @Override
    public void onOpen(WebSocket webSocket, Response response) {
        log.info("翻译服务 -> 实时转写，打开链接：{}", response.toString());
        super.onOpen(webSocket, response);
    }

    @Override
    public void onMessage(WebSocket webSocket, ByteString bytes) {
        log.info("翻译服务[科大讯飞] -> 返回内容长度：{}", bytes.size());
        super.onMessage(webSocket, bytes);
    }

    @Override
    public void onClosing(WebSocket webSocket, int code, String reason) {
        log.info("翻译服务[科大讯飞] -> 关闭连接中：{}，原因：{}", code, reason);
        super.onClosing(webSocket, code, reason);
    }

    @Override
    public void onClosed(WebSocket webSocket, int code, String reason) {
        log.info("翻译服务[科大讯飞] -> 关闭连接：{}，原因：{}", code, reason);
        super.onClosed(webSocket, code, reason);
    }

    @Override
    public void onFailure(WebSocket webSocket, Throwable t, Response response) {
//        log.error("翻译服务[科大讯飞] -> 原因：{}, 错误：{}", response, t);
        super.onFailure(webSocket, t, response);
    }

    /**
     * 生成签名
     *
     * @param apiKey       科大讯飞提供的apiKey
     * @param apiSecretKey 科大讯飞提供的apiSecretKey
     * @param host         科大讯飞的域名
     * @param date         时间
     * @return
     */
    @SneakyThrows
    private String sign(String apiKey, String apiSecretKey, String host, String date) {
        String signSourceStr = String.format("host: %s\ndate: %s\nGET %s HTTP/1.1", host, date, path);
        Mac mac = Mac.getInstance("hmacsha256");
        SecretKeySpec spec = new SecretKeySpec(apiSecretKey.getBytes(StandardCharsets.UTF_8), "hmacsha256");
        mac.init(spec);
        byte[] hexDigits = mac.doFinal(signSourceStr.getBytes(StandardCharsets.UTF_8));
        String sha = Base64.getEncoder().encodeToString(hexDigits);
        String authorization = String.format("api_key=\"%s\", algorithm=\"%s\", headers=\"%s\", signature=\"%s\"", apiKey, "hmac-sha256", "host date request-line", sha);
        return Base64.getEncoder().encodeToString(authorization.getBytes(StandardCharsets.UTF_8));
    }
}
