package com.yunji.ws.service;

import com.yunji.ws.enums.ActionEnum;
import com.yunji.ws.service.impl.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.util.HashMap;
import java.util.Map;

@Service
public class MessageProcessFactory {

    private Map<ActionEnum, IMessageService> map = new HashMap<>();

    @Autowired
    private TextMessageServiceImpl textMessageService;

    @Autowired
    private TtsMessageServiceImpl ttsMessageService;

    @Autowired
    private AsrMessageServiceImpl asrMessageService;

    @Autowired
    private OcrMessageServiceImpl ocrMessageService;

    @Autowired
    private PingMessageServiceImpl pingMessageService;

    /**
     * 初始化构造服务，实现服务调用
     */
    @PostConstruct
    private void init() {
        map.put(ActionEnum.tt, textMessageService);
        map.put(ActionEnum.tts, ttsMessageService);
        map.put(ActionEnum.asr, asrMessageService);
        map.put(ActionEnum.ocr, ocrMessageService);
        map.put(ActionEnum.ping, pingMessageService);
    }

    /**
     * 提供对外接口，实现外部调用
     *
     * @param action
     * @return
     */
    public IMessageService getService(String action) {
        return map.get(ActionEnum.getAction(action));
    }

}
