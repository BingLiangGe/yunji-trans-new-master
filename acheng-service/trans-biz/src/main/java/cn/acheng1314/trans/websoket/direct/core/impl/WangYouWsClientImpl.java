package cn.acheng1314.trans.websoket.direct.core.impl;

import acheng1314.cn.enums.AudioFormatEnum;
import acheng1314.cn.exceptions.NotFoundException;
import acheng1314.cn.exceptions.ValidFailedException;
import cn.acheng1314.trans.enums.TranslationModeEnum;
import cn.acheng1314.trans.websoket.direct.core.Observer;
import cn.acheng1314.trans.websoket.direct.core.Subject;
import cn.acheng1314.trans.websoket.direct.core.abstracts.AbstractWangYouWsClient;
import cn.acheng1314.trans.websoket.direct.core.model.MessageInfo;
import cn.acheng1314.wangyou.model.WangYouResponse;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import okhttp3.Response;
import okhttp3.WebSocket;
import okio.ByteString;
import org.apache.commons.lang3.StringUtils;

import javax.annotation.Nullable;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

@Slf4j
public class WangYouWsClientImpl extends AbstractWangYouWsClient {


    private final Subject sub;

    private final ExecutorService threadExecutor = Executors.newSingleThreadExecutor();

    public WangYouWsClientImpl(String appid, String apiKey, String url, Observer ob) {
        super(appid, apiKey, url);
        sub = new Subject().attach(ob);
        Executors.newSingleThreadScheduledExecutor().scheduleAtFixedRate(this::sendAsr, 0, 5, TimeUnit.MILLISECONDS);
    }

    private String seq;

    private String token;

    private final Object lock = new Object();

    private final ConcurrentLinkedQueue<byte[]> byteQueue = new ConcurrentLinkedQueue<>();

    @Override
    public void onOpen(WebSocket webSocket, Response response) {
        log.info("网优 -> 创建链接成功！{}", response.code());
        isCon = true;
        super.onOpen(webSocket, response);
    }

    @Override
    public void onMessage(WebSocket webSocket, String text) {
        WangYouResponse response = JSONObject.parseObject(text, WangYouResponse.class);
        switch (response.getAction()) {
            case WangYouResponse.ASR_START: {
                if (0 != response.getCode()) {
                    //出错处理
                    log.error("网优 -> asr启动出错，信息：{}", text);
                    release();
                    return;
                }
                break;
            }
            case WangYouResponse.SEND_AUDIO:
                break;
            case WangYouResponse.ASR_END: {
                if (0 != response.getCode()) {
                    log.error("网优 -> 结束asr，出错：{}", text);
                    sub.setMsg(MessageInfo.fail(TranslationModeEnum.ASR.name(), seq, response.getMsg()));
                    release();
                    return;
                }
//                log.info("网优[ASR]回调seq:{}, isLast:{}, 返回消息：{}", seq, response.getIsLast(), response.getData());
                sub.setMsg(MessageInfo.success(TranslationModeEnum.ASR.name(), seq, response.getData()).isLast(response.getIsLast()));
                //成功处理
                if (1 == response.getIsLast()) release();
                break;
            }
            case WangYouResponse.TTS: {
                if (0 != response.getCode()) {
                    sub.setMsg(MessageInfo.fail(TranslationModeEnum.TTS.name(), seq, response.getMsg()));
                    log.error("网优 -> [TTS]出错，回调seq:{},信息：{}", seq, response.getMsg());
                    release();
                    return;
                }
                String url = JSONObject.parseObject(text).getString("url");
                sub.setMsg(MessageInfo.success(TranslationModeEnum.TTS.name(), seq, url));
                log.error("网优 -> [TTS]结束，回调seq:{},发送结果：{}", seq, url);
                release();
                break;
            }
            default:
                log.error("网优 -> 找不到回调指令，返回消息为：{}", text);
        }
        super.onMessage(webSocket, text);
    }

    @Override
    public void onClosing(WebSocket webSocket, int code, String reason) {
        isCon = false;
        webSocket.cancel();
        webSocket.close(1001, "client close");
        log.error("网优 -> 链接关闭！code = {}，reason = {}", code, reason);
        super.onClosing(webSocket, code, reason);
    }

    @Override
    public void onClosed(WebSocket webSocket, int code, String reason) {
        isCon = false;
        webSocket.cancel();
        webSocket.close(1001, "client close");
        log.error("网优 -> 链接关闭！code = {}，reason = {}", code, reason);
        super.onClosed(webSocket, code, reason);
    }

    @Override
    public void onFailure(WebSocket webSocket, Throwable t, @Nullable Response response) {
        isCon = false;
        webSocket.cancel();
        webSocket.close(1001, "client close");
        log.error("网优 -> 链接异常！code = {}，reason = {}", null != response ? response.code() : null, t.getMessage());
        super.onFailure(webSocket, t, response);
    }

    public WangYouWsClientImpl bind(String seq) {
        this.seq = seq;
        return this;
    }

    public void asrStart(String token, String langCode, String dialect, AudioFormatEnum audioFormat) {
        this.token = token;
        threadExecutor.submit(() -> {
            int audioType = 0;
            if (AudioFormatEnum.PCM.equals(audioFormat)) {
                audioType = 1;
            }
            if (AudioFormatEnum.OPUS_OGG.equals(audioFormat)) {
                audioType = 6;
            }
            JSONObject content = new JSONObject();
            content.put("action", WangYouResponse.ASR_START);
            content.put("token", token);
            JSONObject paramsJson = new JSONObject();
            paramsJson.put("language", langCode);//en-US  cmn-Hans-CN
            paramsJson.put("dialect", dialect); //方言标识 //cantonese
            paramsJson.put("encoding", audioType); //1 pcm  6 opus_ogg
            paramsJson.put("sampleRate", 16000);
            content.put("params", paramsJson);
            super.send(content.toJSONString());
            log.info("网优上送 -> 开始asr seq:{}, token:{}, data:{}", seq, token, content.toJSONString()
            );
        });
    }

    /**
     * 上送asr结束符号给网优
     */
    public void endAsr() {
        if (byteQueue.size() > 0) {
            synchronized (lock) {
                byteQueue.forEach(it -> super.send(ByteString.of(it)));
                byteQueue.clear();
            }
        }

        threadExecutor.submit(() -> {
            if (StringUtils.isBlank(this.token)) {
                log.error("网优链接池 -> 发生异常，未找到对应关键信息，请检查是否被回收");
                throw new NotFoundException("链接超时，资源已释放");
            }
            try {
                JSONObject content = new JSONObject();
                content.put("action", WangYouResponse.ASR_SEND_END);
                content.put("token", this.token);
                super.send(content.toJSONString());
                log.info("网优asr结束 -> seq：{}", seq);
            } catch (Exception e) {
                throw new ValidFailedException("资源处理失败");
            }
        });
    }

    public void sendAsr(byte[] bytes) {
        byteQueue.offer(bytes);
    }

    public void sendAsr() {
        synchronized (lock) {
            byte[] poll = byteQueue.poll();
            if (poll != null) threadExecutor.submit(() -> super.send(ByteString.of(poll)));
        }
    }

    /**
     * 上送asr结束符号给网优
     */
    public void tts(String token, String langCode, String dialect, String text) {
        JSONObject content = new JSONObject();
        content.put("action", WangYouResponse.TTS);
        content.put("token", token);

        JSONObject paramsJson = new JSONObject();
        paramsJson.put("language", langCode);
        paramsJson.put("dialect", dialect);
        paramsJson.put("text", text);

        content.put("params", paramsJson);
        super.send(content.toJSONString());
        log.info("网优 -> [TTS]请求参数：{}", content.toJSONString());
    }

    @Override
    public void checkCon() {
        if (!isCon) super.init(initUrl());
    }

    private void release() {
        this.token = null;
        this.seq = null;
        this.byteQueue.clear();
    }

}