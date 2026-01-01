package cn.acheng1314.trans.websoket.direct.core.impl;

import acheng1314.cn.exceptions.BusinessException;
import cn.acheng1314.netty.pojo.Session;
import cn.acheng1314.trans.ats.iflytek.IflytekAsrWebSocketSupplier;
import cn.acheng1314.trans.ats.iflytek.IflytekProperty;
import cn.acheng1314.trans.ats.model.AtsRequest;
import cn.acheng1314.trans.cache.ChannelsLanguageCache;
import cn.acheng1314.trans.entity.TransLangChannels;
import cn.acheng1314.trans.enums.TranslationModeEnum;
import cn.acheng1314.trans.enums.TranslatorNameEnum;
import cn.acheng1314.trans.websoket.direct.component.DirectSeqComponent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class IflytekAsrService {

    @Autowired
    private IflytekAsrWebSocketSupplier iflytekAsrWebSocketSupplier;

    @Autowired
    private IflytekProperty iflytekProperty;

    @Autowired
    private ChannelsLanguageCache channelsLanguageCache;

    @Autowired
    private DirectSeqComponent directSeqComponent;

    /**
     * 请求路由
     *
     * @param session 客户端管道
     * @param request 客户端消息
     */
    public void process(Session session, AtsRequest request) {

        switch (request.getFlag()) {
            case "start": {
                TransLangChannels languageModel = channelsLanguageCache.getLanguageModel(request.getFrom(), TranslatorNameEnum.IFLYTEK, TranslationModeEnum.ASR);
                if (null == languageModel){
                    return;
                }
                iflytekAsrWebSocketSupplier.scheduled();
                iflytekAsrWebSocketSupplier.initWebSocket(iflytekProperty, request, languageModel.getLanguageCode(), session);
                break;
            }
            case "end": {
                iflytekAsrWebSocketSupplier.sendEnd(request.getSeq());
                directSeqComponent.remove(request.getSeq());
                break;
            }
            default:
                throw new BusinessException("错误的指令");
        }
    }

    /**
     * @param seq   seq
     * @param bytes 音频流
     */
    public void doing(String seq, byte[] bytes) {
        try {
            iflytekAsrWebSocketSupplier.send(seq, bytes);
        } catch (Exception e) {
            log.error("系统异常：", e);
        }
    }
}
