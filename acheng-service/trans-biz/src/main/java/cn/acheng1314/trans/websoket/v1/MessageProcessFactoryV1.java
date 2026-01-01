package cn.acheng1314.trans.websoket.v1;

import cn.acheng1314.trans.enums.ActionEnum;
import cn.acheng1314.trans.service.impl.PingMessageV1ServiceImpl;
import cn.acheng1314.trans.websoket.v1.impl.p2p.P2pAckMessageImpl;
import cn.acheng1314.trans.websoket.v1.impl.p2p.P2pMessageImpl;
import cn.acheng1314.trans.websoket.v1.impl.realtime.RealTimeTransferMessageV1ServiceImpl;
import cn.acheng1314.trans.websoket.v1.impl.translate.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.util.HashMap;
import java.util.Map;

@Service
public class MessageProcessFactoryV1 {

    private final Map<ActionEnum, IMessageV1Service> map = new HashMap<>();

    @Autowired
    private TextToVoiceMessageV1ServiceImpl textToVoiceMessageServiceImpl;

    @Autowired
    private TextToTextMessageV1ServiceImpl textToTextMessageServiceImpl;

    @Autowired
    private VoiceToTextMessageV1ServiceImpl voiceToTextMessageServiceImpl;

    @Autowired
    private VoiceToVoiceMessageV1ServiceImpl voiceToVoiceMessageServiceImpl;

    @Autowired
    private RealTimeTransferMessageV1ServiceImpl realTimeTransferMessageService;

    @Autowired
    private PingMessageV1ServiceImpl pingMessageService;

    @Autowired
    private TSMessageV1ServiceImpl tsMessageV1Service;

    @Autowired
    private ATMessageV1ServiceImpl atMessageV1Service;

    @Autowired
    private P2pMessageImpl p2pMessage;

    @Autowired
    private AWUMessageImpl awuMessage;

    @Autowired
    private QuickMessageV1ServiceImpl quickMessageV1Service;

    /**
     * 初始化构造服务，实现服务调用
     */
    @PostConstruct
    private void init() {
        /**
         * 新版 TT,TTS,ASR,ATS服务
         */
        map.put(ActionEnum.tt, textToTextMessageServiceImpl);
        map.put(ActionEnum.ts, tsMessageV1Service);
        map.put(ActionEnum.at, atMessageV1Service);
        map.put(ActionEnum.tts, textToVoiceMessageServiceImpl);
        map.put(ActionEnum.asr, voiceToTextMessageServiceImpl);
        map.put(ActionEnum.ats, voiceToVoiceMessageServiceImpl);
        map.put(ActionEnum.stn, realTimeTransferMessageService);
        map.put(ActionEnum.ping, pingMessageService);
        map.put(ActionEnum.p2p, p2pMessage);
        map.put(ActionEnum.trans_asr_warm_up, awuMessage);
        map.put(ActionEnum.quick, quickMessageV1Service);
    }

    /**
     * 提供对外接口，实现外部调用
     *
     * @param action
     * @return
     */
    public IMessageV1Service getService(String action) {
        return map.get(ActionEnum.getAction(action));
    }

}
