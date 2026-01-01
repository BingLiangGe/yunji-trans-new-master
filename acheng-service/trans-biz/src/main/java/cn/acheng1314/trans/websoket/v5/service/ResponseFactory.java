package cn.acheng1314.trans.websoket.v5.service;

import cn.acheng1314.trans.websoket.v5.service.responseSend.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.util.HashMap;
import java.util.Map;

@Service
public class ResponseFactory {

    private final Map<String, ResponseSendService> map = new HashMap<>();
    @Autowired
    private AsrResponseServiceImpl asrResponseService;
    @Autowired
    private AtResponseServiceImpl atResponseService;
    @Autowired
    private AtsResponseServiceImpl atsResponseService;
    @Autowired
    private TtResponseServiceImpl ttResponseService;
    @Autowired
    private TtsResponseServiceImpl ttsResponseService;
    @Autowired
    private TsResponseServiceImpl tsResponseService;
    @Autowired
    private RAsrResponseServiceImpl rAsrResponseService;

    @PostConstruct
    private void init() {
        map.put("ASR", asrResponseService);
        map.put("AT", atResponseService);
        map.put("ATS", atsResponseService);
        map.put("TT", ttResponseService);
        map.put("TTS", ttsResponseService);
        map.put("TS", tsResponseService);
        map.put("RASR", rAsrResponseService);
    }

    public ResponseSendService getService(String action) {
        return map.get(action);
    }
}
