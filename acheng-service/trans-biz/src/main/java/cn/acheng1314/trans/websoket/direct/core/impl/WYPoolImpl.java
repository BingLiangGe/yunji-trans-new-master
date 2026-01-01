package cn.acheng1314.trans.websoket.direct.core.impl;

import acheng1314.cn.enums.AudioFormatEnum;
import cn.acheng1314.trans.enums.TranslationModeEnum;
import cn.acheng1314.trans.websoket.direct.callback.WyAsrCallBack;
import cn.acheng1314.trans.websoket.direct.callback.WyTtsCallBack;
import cn.acheng1314.trans.websoket.direct.core.Observer;
import cn.acheng1314.trans.websoket.direct.core.WyPool;
import cn.acheng1314.trans.websoket.direct.core.abstracts.AbstractWsPool;
import cn.acheng1314.trans.websoket.direct.core.model.MessageInfo;
import cn.acheng1314.trans.websoket.direct.property.WangYouProperty;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

@Slf4j
public class WYPoolImpl extends AbstractWsPool<WangYouWsClientImpl> implements WyPool, Observer {

    private final WangYouProperty property;

    //心跳链接
    private final HeartbeatWsClientImpl heartbeatClient;

    //心跳状态
    private Boolean heartbeat = false;

    @Autowired
    private WyTtsCallBack wyTtsCallBack;

    @Autowired
    private WyAsrCallBack wyAsrCallBack;

    public WYPoolImpl(WangYouProperty property) {
        super(property.getPoolCoreSize(), property.getPoolMaximumSize(), property.getKeepAlineTime(), TimeUnit.SECONDS);
        this.property = property;
//        super.prestartAllCoreWs();
        this.heartbeatClient = new HeartbeatWsClientImpl(property.getAppId(), property.getApiKey(), property.getUrl(), this);
    }

    public WYPoolImpl callBackBind(WyAsrCallBack wyAsrCallBack, WyTtsCallBack wyTtsCallBack) {
        this.wyAsrCallBack = wyAsrCallBack;
        this.wyTtsCallBack = wyTtsCallBack;
        return this;
    }


    @Override
    public WangYouWsClientImpl initWs() {
        return new WangYouWsClientImpl(property.getAppId(), property.getApiKey(), property.getUrl(), this);
    }

    @Override
    public void update(MessageInfo info) {
        //收到心跳链接消息
        switch (info.getType()) {
            case "OPEN": {
                heartbeat = true;
                break;
            }
            case "CLOSE": {
                heartbeat = false;
                break;
            }
            default: {
                try {
                    //如果没有正在使用的服务 直接返回
                    if (!isUse(info.getSeq())) {
                        log.error("网优 -> 资源已被释放，无法回调的信息：{}", JSON.toJSONString(info));
                        return;
                    }
                    // 释放连接
                    if (TranslationModeEnum.ASR.name().equalsIgnoreCase(info.getType()) && info.isSuccess() && 1 == info.getIsLast()) {
                        release(info.getSeq());
                    }
                    if (TranslationModeEnum.TTS.name().equalsIgnoreCase(info.getType())) {
                        release(info.getSeq());
                    }
                    // 发起回调
                    switch (TranslationModeEnum.getTranslationMode(info.getType())) {
                        case ASR: {
                            wyAsrCallBack.callback(info.isSuccess(), info.getSeq(), info.getMsg(), info.getData(), () -> release(info.getSeq()));
                            break;
                        }
                        case TTS: {
                            wyTtsCallBack.callback(info.isSuccess(), info.getSeq(), info.getMsg(), info.getData());
                        }
                    }
                } catch (Exception e) {
                    log.error("网优 -> 处理信息失败，返回消息失败：{}", JSON.toJSONString(info));
                    release(info.getSeq());
                }
            }
        }
    }

    @Override
    public void asrStart(String seq, String token, String langCode, String dialect, AudioFormatEnum audioFormat) {
        WangYouWsClientImpl wsClient = bind(seq);
        if (heartbeat) wsClient.checkCon();
        //发送asr开始标志
        wsClient.bind(seq).asrStart(token, langCode, dialect, audioFormat);
    }

    @Override
    public void sendAsr(String seq, byte[] audioBytes) {
        bind(seq).sendAsr(audioBytes);
    }

    @Override
    public void endAsr(String seq) {
        bind(seq).endAsr();
    }

    @Override
    public void tts(String seq, String token, String langCode, String dialect, String text) {
        //获取连接
        WangYouWsClientImpl wsClient = bind(seq);
        if (heartbeat) wsClient.checkCon();
        //发送asr开始标志
        wsClient.bind(seq).tts(token, langCode, dialect, text);
    }

    public static void main(String[] args) throws IOException, InterruptedException {
        WangYouProperty wangYouProperty = new WangYouProperty();
        wangYouProperty.setApiKey("72334b64716a3453ab15965d73c25109");
        wangYouProperty.setAppId("xo7yc6x");
        wangYouProperty.setUrl("http://47.244.168.160:8700/ws");
        wangYouProperty.setKeepAlineTime(10000L);
        wangYouProperty.setPoolCoreSize(10);
        wangYouProperty.setPoolMaximumSize(100);
        WyPool remoteWYPool = new WYPoolImpl(wangYouProperty);
        Thread.sleep(3000);

        /**
         * ASR
         */
//        remoteWYPool.asrStart("123", "8C6SnKqwP50fA6stEox1JmLdfEOTDMrvE-FhVyCVBF7-9SumygS3EXBqWwO-nk9tvObZ2Cr6pWAEFgY4ZQkIrQ", "cmn-Hans-CN", null, AudioFormatEnum.PCM);
//        byte[] bytes = new byte[1280];
//        FileInputStream stream = new FileInputStream("/Users/x-tan/Desktop/file/test.pcm");
//        while (-1 != stream.read(bytes)) {
//            remoteWYPool.sendAsr("123", bytes);
//            Thread.sleep(40);
//        }
//        remoteWYPool.endAsr("123");

        /**
         * TTS
         */
        remoteWYPool.tts("123", "8C6SnKqwP50fA6stEox1JmLdfEOTDMrvE-FhVyCVBF7-9SumygS3EXBqWwO-nk9tvObZ2Cr6pWAEFgY4ZQkIrQ", "cmn-Hans-CN", null, "你好啊，我叫1234");
    }
}
