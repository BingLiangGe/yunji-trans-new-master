package cn.acheng1314.trans.websoket.v5.service;

import acheng1314.cn.exceptions.BusinessException;
import cn.acheng1314.trans.enums.ActionEnum;
import cn.acheng1314.trans.websoket.v5.service.impl.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.util.HashMap;
import java.util.Map;

@Service
public class MessageProcessFactoryV5 {

    private final Map<ActionEnum, IMessageV5Service> map = new HashMap<>();

    @Autowired
    private ASRMessageV5ServiceImpl asrMessageV5Service;

    @Autowired
    private ATMessageV5ServiceImpl atMessageV5Service;

    @Autowired
    private ATSMessageV5ServiceImpl atsMessageV5Service;

    @Autowired
    private TTMessageV5ServiceImpl textToTextMessageV5Service;

    @Autowired
    private TSMessageV5ServiceImpl tsMessageV5Service;

    @Autowired
    private TTSMessageV5ServiceImpl textToVoiceMessageV5Service;

    @Autowired
    private RASRMessageV5ServiceImpl rasrMessageV5Service;

    /**
     * 初始化构造服务，实现服务调用
     */
    @PostConstruct
    private void init() {
        /**
         * 新版 ,AT,ASR,ATS服务
         */
        map.put(ActionEnum.asr, asrMessageV5Service);
        map.put(ActionEnum.ats, atsMessageV5Service);
        map.put(ActionEnum.at, atMessageV5Service);
        map.put(ActionEnum.tt, textToTextMessageV5Service);
        map.put(ActionEnum.tts, textToVoiceMessageV5Service);
        map.put(ActionEnum.ts, tsMessageV5Service);
        map.put(ActionEnum.rasr, rasrMessageV5Service);

    }

    /**
     * 提供对外接口，实现外部调用
     *
     * @param action
     * @return
     */
    public IMessageV5Service getService(String action) {
        ActionEnum action1 = ActionEnum.getAction(action);
        if(null == action1) throw new BusinessException("指令错误！");
        return map.get(action1);
    }
}
