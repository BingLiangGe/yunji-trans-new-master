package cn.acheng1314.trans.websoket.v2.service;

import cn.acheng1314.trans.enums.WebSocketServerEnum;
import cn.acheng1314.trans.service.impl.PingMessageV2ServiceImpl;
import cn.acheng1314.trans.websoket.v2.service.impl.realtime.RealTimeTransferMessageV2ServiceImpl;
import cn.acheng1314.trans.websoket.v2.service.impl.translate.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.util.HashMap;
import java.util.Map;

@Service
public class MessageProcessFactoryV2 {

    private final Map<WebSocketServerEnum, IMessageV2Service> map = new HashMap<>();

    @Autowired
    private TextToVoiceMessageV2ServiceImpl textToVoiceMessageServiceImpl;

    @Autowired
    private TextToTextMessageV2ServiceImpl textToTextMessageServiceImpl;

    @Autowired
    private VoiceToTextMessageV2ServiceImpl voiceToTextMessageServiceImpl;

    @Autowired
    private VoiceToVoiceMessageV2ServiceImpl voiceToVoiceMessageServiceImpl;

    @Autowired
    private RealTimeTransferMessageV2ServiceImpl realTimeTransferMessageService;

    @Autowired
    private CommonWordsMessageV2ServiceImpl commonWordsMessageServiceImpl;

    @Autowired
    private ASRWarmUpMessageV2ServiceImpl asrWarmUpMessageServiceImpl;

    @Autowired
    private PingMessageV2ServiceImpl pingMessageService;

    /**
     * 初始化构造服务，实现服务调用
     */
    @PostConstruct
    private void init() {
        /**
         * 新版 TT,TTS,ASR,ATS服务
         */
        map.put(WebSocketServerEnum.tt, textToTextMessageServiceImpl);
        map.put(WebSocketServerEnum.tts, textToVoiceMessageServiceImpl);
        map.put(WebSocketServerEnum.asr, voiceToTextMessageServiceImpl);
        map.put(WebSocketServerEnum.ats, voiceToVoiceMessageServiceImpl);
        map.put(WebSocketServerEnum.stn, realTimeTransferMessageService);
        map.put(WebSocketServerEnum.cw, commonWordsMessageServiceImpl);
        map.put(WebSocketServerEnum.asr_warm_up, asrWarmUpMessageServiceImpl);
        map.put(WebSocketServerEnum.tts_url, textToVoiceMessageServiceImpl);
        map.put(WebSocketServerEnum.ping, pingMessageService);
    }

    /**
     * 提供对外接口，实现外部调用
     *
     * @param action
     * @return
     */
    public IMessageV2Service getService(String action) {
        return map.get(WebSocketServerEnum.getEnum(action));
    }

}
