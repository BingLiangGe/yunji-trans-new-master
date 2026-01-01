package cn.acheng1314.wangyou;


import acheng1314.cn.exceptions.BusinessException;
import acheng1314.cn.exceptions.NotFoundException;
import acheng1314.cn.util.PcmMp3;
import acheng1314.cn.util.okhttp.HttpMethod;
import acheng1314.cn.util.okhttp.OkUtil;
import acheng1314.cn.util.okhttp.utils.FileUtil;
import cn.acheng1314.wangyou.callback.WangYouCallBack;
import cn.acheng1314.wangyou.callback.WangYouTtsCallBack;
import cn.acheng1314.wangyou.model.WangYouResponse;
import cn.acheng1314.wangyou.model.WangYouTtsDTO;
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

import java.io.FileNotFoundException;
import java.io.UnsupportedEncodingException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URLEncoder;
import java.security.SignatureException;

import static cn.acheng1314.wangyou.model.WangYouResponse.TTS;


/**
 * 网优TTSwebSocket链接工具
 *
 * @author cheng
 */
@Slf4j
public class WangYouTTSWebSocket extends WebSocketListener {
    private final String appid;
    private final String apiKey;
    private final String url;
    private WebSocket webSocket;
    private WangYouCallBack callBack;
    private WangYouTtsDTO wangYouTtsDTO;
    private boolean isConnected = false;

    public static void main(String[] args) throws FileNotFoundException {
        byte[] bytes = FileUtil.file2byte("/Users/apple/Desktop/音频/德语音频.mp3");
        byte[] bytes1 = PcmMp3.mp3ToPcm(bytes);
        FileUtil.bytes2File(bytes1, "/Users/apple/Desktop/音频/德语音频.pcm");
    }

    public WangYouTTSWebSocket(String appid, String apiKey, String url, WangYouCallBack callBack) {
        this.appid = appid;
        this.apiKey = apiKey;
        this.url = url;
        this.wangYouTtsDTO = new WangYouTtsDTO();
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

    @Override
    public void onMessage(WebSocket webSocket, String text) {
        log.info(text);
        super.onMessage(webSocket, text);
        WangYouResponse wangYouResponse = JSONObject.parseObject(text, WangYouResponse.class);
        if (0 != wangYouResponse.getCode()) {
            String asrSeq = this.wangYouTtsDTO.seqTag;
            new Thread(() -> {
                log.info("callback.ttsError:{}, seq:{},msg:{}", this.wangYouTtsDTO.callBack, asrSeq, wangYouResponse.getMsg());
                this.callBack.ttsError(asrSeq);
                this.wangYouTtsDTO.callBack.ttsError(asrSeq, wangYouResponse.getMsg());
                this.rest();
                this.wangYouTtsDTO.callBack = null;
                this.wangYouTtsDTO.seqTag = null;
            }).start();
            return;
        }
        switch (wangYouResponse.getAction()) {
            case TTS: {
                new Thread(() -> {
                    this.callBack.ttsResult(this.wangYouTtsDTO.seqTag);
                    this.wangYouTtsDTO.callBack.ttsResult(this.wangYouTtsDTO.seqTag, this.wangYouTtsDTO.imei, this.wangYouTtsDTO.deviceToken, wangYouResponse.getData());
                    this.wangYouTtsDTO.rest();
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

        webSocket.cancel();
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

        webSocket.cancel();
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
        webSocket.cancel();
        this.webSocket = null;
        this.rest();
        try {
            createWs();
        } catch (Exception e) {
            log.info("网优 -> 链接丢失");
        }
    }


    public void tts(String seqTag, String imei, String deviceToken, String text, String langCode, String dialect, WangYouTtsCallBack callBack) throws NotFoundException {
        if (!isConnected) {
            //强制关闭连接，再重连
            webSocket.cancel();
            webSocket = null;
            this.rest();
            try {
                createWs();
            } catch (Exception e) {
                log.info("网优ws -> 异常：", e);
                throw new NotFoundException("网优连接丢失！");
            }
        }
        this.wangYouTtsDTO.imei = imei;
        this.wangYouTtsDTO.callBack = callBack;
        this.wangYouTtsDTO.seqTag = seqTag;
        this.wangYouTtsDTO.deviceToken = deviceToken;
        this.wangYouTtsDTO.langCode = langCode;
        this.wangYouTtsDTO.audioFormat = null;
        this.wangYouTtsDTO.ttsData = text;

        JSONObject content = new JSONObject();
        content.put("action", "tts");
        content.put("token", deviceToken);

        JSONObject paramsJson = new JSONObject();
        paramsJson.put("dialect", dialect);
        paramsJson.put("language", langCode);//en-US  cmn-Hans-CN
        paramsJson.put("text", text);

        content.put("params", paramsJson);
        this.webSocket.send(content.toJSONString());
    }

    protected void rest() {
        this.wangYouTtsDTO.rest();
    }

    /**
     * 强制关闭，小心使用
     */
    public void close() {
        //强制关闭连接，再重连
        webSocket.cancel();
        webSocket = null;
        this.callBack = null;
        this.wangYouTtsDTO = null;
        this.rest();
    }
}
