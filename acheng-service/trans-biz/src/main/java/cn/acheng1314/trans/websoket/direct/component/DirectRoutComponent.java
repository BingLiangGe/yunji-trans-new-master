package cn.acheng1314.trans.websoket.direct.component;

import cn.acheng1314.netty.pojo.Session;
import cn.acheng1314.trans.ats.model.AtsRequest;
import cn.acheng1314.trans.ats.service.WangYouAsrRouteService;
import cn.acheng1314.trans.enums.TranslatorNameEnum;
import cn.acheng1314.trans.websoket.direct.core.impl.IflytekAsrService;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class DirectRoutComponent {

    @Autowired
    private DirectWeightComponent directWeightComponent;

    @Autowired
    private DirectSeqComponent directSeqComponent;

    @Autowired
    private WangYouAsrRouteService wangYouAsrRouteService;

    @Autowired
    private IflytekAsrService iflytekAsrService;

    @Autowired
    private SeqAndSessionIdComponent seqAndSessionIdComponent;


    public void route(Session session, String message) {

        log.info("翻译直连请求 请求参数:{}", message);

        AtsRequest atsRequest = JSONObject.parseObject(message, AtsRequest.class);

        seqAndSessionIdComponent.setSeq(session.id().asLongText(), atsRequest.getSeq());

        TranslatorNameEnum translator = directSeqComponent.getTranslator(atsRequest.getSeq());
        if (null == translator){
            translator = directWeightComponent.election(atsRequest.getFrom());
            log.info("未查询到翻译者 重新获取翻译者 翻译者为:{}, seq:{}", translator.name(), atsRequest.getSeq());
            directSeqComponent.setTranslator(atsRequest.getSeq(), translator);
        }

        switch (translator) {
            case IFLYTEK:
                iflytekAsrService.process(session, atsRequest);
                break;
            case WANGYOU:
                wangYouAsrRouteService.process(session, atsRequest);
                break;
        }
    }

    public void doing(String sessionId, byte[] bytes){

        String seq = seqAndSessionIdComponent.getSeq(sessionId);
//
        TranslatorNameEnum translator = directSeqComponent.getTranslator(seq);
        if (null == translator){
            log.info("doing未找到翻译者，sessionId：{}", sessionId);
            return;
        }

        switch (translator) {
            case IFLYTEK:
                iflytekAsrService.doing(seq, bytes);
                break;
            case WANGYOU:
                wangYouAsrRouteService.doing(sessionId, bytes);
                break;
        }
    }

}
