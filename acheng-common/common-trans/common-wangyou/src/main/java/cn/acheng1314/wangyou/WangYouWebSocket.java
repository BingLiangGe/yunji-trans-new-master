package cn.acheng1314.wangyou;


import acheng1314.cn.enums.AudioFormatEnum;
import acheng1314.cn.enums.AudioRateEnum;
import acheng1314.cn.exceptions.BusinessException;
import acheng1314.cn.exceptions.NotFoundException;
import acheng1314.cn.exceptions.ValidFailedException;
import acheng1314.cn.util.okhttp.HttpMethod;
import acheng1314.cn.util.okhttp.OkUtil;
import cn.acheng1314.wangyou.callback.WangYouAsrCallBack;
import cn.acheng1314.wangyou.callback.WangYouCallBack;
import cn.acheng1314.wangyou.model.WangYouAsrDTO;
import cn.acheng1314.wangyou.model.WangYouResponse;
import cn.acheng1314.wangyou.utils.WangYouHmacSha1;
import cn.acheng1314.wangyou.utils.WangYouMD5Util;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Charsets;
import lombok.extern.slf4j.Slf4j;
import okhttp3.HttpUrl;
import okhttp3.Response;
import okhttp3.WebSocket;
import okhttp3.WebSocketListener;
import okio.ByteString;
import org.apache.commons.lang3.StringUtils;

import java.io.UnsupportedEncodingException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URLEncoder;
import java.security.SignatureException;
import java.util.concurrent.ConcurrentHashMap;

import static cn.acheng1314.wangyou.model.WangYouResponse.*;


/**
 * 网优webSocket链接工具
 *
 * @author cheng
 */
@Slf4j
public class WangYouWebSocket extends WebSocketListener {
    private final String appid;
    private final String apiKey;
    private final String url;
    private WebSocket webSocket;
    private WangYouCallBack callBack;
    private WangYouAsrDTO wangYouAsrDTO;
    private boolean canEnd = false;
    private boolean isConnected = false;

    public boolean isCanEnd(){
        return this.canEnd;
    }

    public void endCallback(String seq){
        callBack.asrError(seq);
    }

    public WangYouWebSocket(String appid, String apiKey, String url, WangYouCallBack callBack) {
        this.appid = appid;
        this.apiKey = apiKey;
        this.url = url;
        this.wangYouAsrDTO = new WangYouAsrDTO();
        this.callBack = callBack;
        createWs();
    }

    private void createWs() {
        long timeTag = System.currentTimeMillis();
        String md5Str = WangYouMD5Util.md5(this.appid + timeTag);
        if (StringUtils.isBlank(md5Str)) {
            throw new BusinessException("网优构建签名异常！");
        }

        try {
            String sign = URLEncoder.encode(WangYouHmacSha1.hmacSHA1Encrypt(md5Str, this.apiKey), Charsets.UTF_8.name());
            HttpUrl httpUrl = HttpUrl.parse(this.url).newBuilder().
                    addQueryParameter("signa", sign).
                    addQueryParameter("ts", String.valueOf(timeTag)).
                    addQueryParameter("appid", appid).
                    build();
            URI uri = new URI(httpUrl.toString().replace("http://", "ws://").replace("https://", "wss://"));
            this.webSocket = OkUtil.instance(uri.toString())
                    .method(HttpMethod.WS)
                    .header("Sec-WebSocket-Version", "13")
                    .initWs(this);
        } catch (SignatureException | URISyntaxException | UnsupportedEncodingException e) {
            throw new BusinessException("签名异常:", e);
        }

    }

    @Override
    public void onOpen(WebSocket webSocket, Response response) {
        super.onOpen(webSocket, response);
        log.info("链接就绪");
        this.isConnected = true;
    }

    private final ConcurrentHashMap<String, Integer> indexMap = new ConcurrentHashMap<>();

    @Override
    public void onMessage(WebSocket webSocket, String text) {
        log.info(text);
        super.onMessage(webSocket, text);
        WangYouResponse wangYouResponse = JSONObject.parseObject(text, WangYouResponse.class);
        switch (wangYouResponse.getAction()) {
            case ASR_START: {
                if (0 != wangYouResponse.getCode()) {
                    String asrSeq = this.wangYouAsrDTO.seqTag;
                    this.callBack.asrError(asrSeq);
                    this.wangYouAsrDTO.callBack.asrError(asrSeq, wangYouResponse.getMsg());
                    indexMap.remove(asrSeq);
                    this.rest();
                    this.wangYouAsrDTO.callBack = null;
                    this.wangYouAsrDTO.seqTag = null;
                    return;
                }
                this.wangYouAsrDTO.callBack.asrCanDoing(this.wangYouAsrDTO.seqTag, this.wangYouAsrDTO.deviceToken);
                canEnd = true;
                break;
            }
            case SEND_AUDIO: {
                break;
            }
            case ASR_END: {
                if (0 != wangYouResponse.getCode()) {
                    String asrSeq = this.wangYouAsrDTO.seqTag;
                    this.callBack.asrError(asrSeq);
                    this.wangYouAsrDTO.callBack.asrError(asrSeq, wangYouResponse.getMsg());
                    indexMap.remove(asrSeq);
                    this.rest();
                    this.wangYouAsrDTO.callBack = null;
                    this.wangYouAsrDTO.seqTag = null;
                    return;
                }
                String seqTag = this.wangYouAsrDTO.seqTag;
                if (indexMap.containsKey(seqTag)) {
                    indexMap.put(seqTag, indexMap.get(seqTag) + 1);
                } else {
                    indexMap.put(seqTag, 1);
                }
                boolean isEnd = 1 == wangYouResponse.getIsLast();
                new Thread(() -> {
                    this.wangYouAsrDTO.callBack.asrResult(seqTag, this.wangYouAsrDTO.imei, this.wangYouAsrDTO.deviceToken, wangYouResponse.getData(), isEnd, indexMap.get(seqTag));
                    if (isEnd) {
                        this.callBack.asrResult(seqTag, true);
                        this.wangYouAsrDTO.rest();
                    }
                }).start();
                break;
            }
            default:
                this.rest();
                break;
        }
    }

    @Override
    public void onMessage(WebSocket webSocket, ByteString bytes) {
        super.onMessage(webSocket, bytes);
    }

    @Override
    public void onClosing(WebSocket webSocket, int code, String reason) {
        log.info("网优 -> 链接正在关闭：{}：{}", code, reason);
        this.isConnected = false;
        super.onClosing(webSocket, code, reason);
        if (null != this.webSocket) this.webSocket.cancel();
        this.webSocket = null;
        this.rest();
        try {
            createWs();
        } catch (Exception e) {
            log.info("网优 -> 链接丢失");
        }
    }

    @Override
    public void onClosed(WebSocket webSocket, int code, String reason) {
        log.info("网优 -> 链接关闭：{}：{}", code, reason);
        this.isConnected = false;
        super.onClosed(webSocket, code, reason);
        if (null != this.webSocket) this.webSocket.cancel();
        this.webSocket = null;
        this.rest();
        try {
            createWs();
        } catch (Exception e) {
            log.info("网优 -> 链接丢失");
        }
    }

    @Override
    public void onFailure(WebSocket webSocket, Throwable t, Response response) {
        log.info("网优 -> 链接关闭，异常：{}", t.getMessage());
        this.isConnected = false;
        super.onFailure(webSocket, t, response);
        if (null != this.webSocket) this.webSocket.cancel();
        this.webSocket = null;
        this.rest();
        try {
            createWs();
        } catch (Exception e) {
            log.info("网优 -> 链接丢失");
        }
    }

    public void startAsr(String seqTag, String imei, String deviceToken, String langCode, String dialect, AudioFormatEnum audioFormat, AudioRateEnum audioRate, WangYouAsrCallBack callBack) {
        if (!isConnected) {
            //强制关闭连接，再重连
            if (null != this.webSocket) this.webSocket.cancel();
            webSocket = null;
            this.rest();
            try {
                createWs();
            } catch (Exception e) {
                log.info("网优ws -> 异常：", e);
                throw new NotFoundException("网优连接丢失！");
            }
        }

        int audioType = 1;
        switch (audioFormat) {
            case PCM: {
                audioType = 1;
            }
            break;
            case OPUS_OGG: {
                audioType = 6;
            }
            break;
            default:
                throw new ValidFailedException(String.format("audio type %s not supported!", audioFormat.getValue()));
        }
        this.wangYouAsrDTO.seqTag = seqTag;
        this.wangYouAsrDTO.callBack = callBack;
        this.wangYouAsrDTO.imei = imei;
        this.wangYouAsrDTO.deviceToken = deviceToken;
        this.wangYouAsrDTO.langCode = langCode;
        this.wangYouAsrDTO.audioFormat = audioFormat;
        this.wangYouAsrDTO.audioRate = audioRate;
        this.wangYouAsrDTO.isEnd = Boolean.FALSE;

        JSONObject content = new JSONObject();
        content.put("action", "startAsr");
        content.put("token", deviceToken);

        JSONObject paramsJson = new JSONObject();
        paramsJson.put("language", langCode);//en-US  cmn-Hans-CN
        paramsJson.put("dialect", dialect);//方言标识 //cantonese
        paramsJson.put("encoding", audioType); //1 pcm  6 opus_ogg
        paramsJson.put("sampleRate", audioRate.getRate());

        content.put("params", paramsJson);
        this.webSocket.send(content.toJSONString());
    }

    /**
     * 上送asr结束符号给网优
     */
    public void endAsr() throws NotFoundException {
        if (!isConnected) {
            //强制关闭连接，再重连
            if (null != this.webSocket) this.webSocket.cancel();
            this.webSocket = null;
            this.rest();
            try {
                createWs();
            } catch (Exception e) {
                log.info("网优ws -> 异常：", e);
                throw new NotFoundException("网优连接丢失！");
            }
        }

        JSONObject content = new JSONObject();
        content.put("action", "endAsr");
        content.put("token", this.wangYouAsrDTO.deviceToken);
        this.webSocket.send(content.toJSONString());
        this.canEnd = false;//重置 canEnd
    }

    public void sendAsr(byte[] audioBytes) throws NotFoundException {
        if (!isConnected) {
            //强制关闭连接，再重连
            if (null != this.webSocket) this.webSocket.cancel();
            webSocket = null;
            this.rest();
            try {
                createWs();
            } catch (Exception e) {
                log.info("网优ws -> 异常：", e);
                throw new NotFoundException("网优连接丢失！");
            }
        }

        this.webSocket.send(ByteString.of(audioBytes));
        this.wangYouAsrDTO.asrData.add(audioBytes);
    }

    protected void rest() {
        this.wangYouAsrDTO.rest();
    }

    /**
     * 强制关闭，小心使用
     */
    public void close() {
        //强制关闭连接，再重连
        if (null != this.webSocket) this.webSocket.cancel();
        webSocket = null;
        this.callBack = null;
        this.wangYouAsrDTO = null;
        this.rest();
    }
}
