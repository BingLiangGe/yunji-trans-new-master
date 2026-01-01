package cn.acheng1314.trans.ats.service;

import acheng1314.cn.exceptions.BusinessException;
import acheng1314.cn.exceptions.ParamsException;
import acheng1314.cn.util.Assert;
import cn.acheng1314.netty.pojo.Session;
import cn.acheng1314.trans.cache.ChannelsLanguageCache;
import cn.acheng1314.trans.components.SessionMsgComponent;
import cn.acheng1314.trans.entity.TransLangChannels;
import cn.acheng1314.trans.enums.ResponseStatusEnum;
import cn.acheng1314.trans.enums.TranslationModeEnum;
import cn.acheng1314.trans.enums.TranslatorNameEnum;
import cn.acheng1314.trans.ats.model.AtsRequest;
import cn.acheng1314.trans.ats.wangyou.WangYouSubscriberFactory;
import cn.acheng1314.trans.websoket.direct.component.DirectSeqComponent;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class WangYouAsrRouteService {

    @Autowired
    private WangYouSubscriberFactory factory;

    @Autowired
    private SessionMsgComponent sessionComponent;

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
//        try {
        Assert.check(StringUtils.isBlank(request.getSeq()), "唯一标记有误");
        Assert.check(StringUtils.isBlank(request.getFlag()), "指令不能为空");
        Assert.check(!("start".equalsIgnoreCase(request.getFlag()) || "end".equalsIgnoreCase(request.getFlag())), "翻译过程有误，请重试");
        log.info("【网优-ATS】-> 请求seq：{}, 请求动作：{}, 请求内容：{}", request.getSeq(), request.getFlag(), JSONObject.toJSONString(request));
        switch (request.getFlag()) {
            case "start": {
                if (StringUtils.isBlank(request.getFormat())) {
                    sessionComponent.fail(session, ResponseStatusEnum.AUDIO_FORMAT_FAIL);
                    return;
                }
                if (null == request.getFrom() || 0 == request.getFrom()) {
                    sessionComponent.fail(session, ResponseStatusEnum.SOURCE_LANG_NOT_FOUND);
                    return;
                }
                if (null != request.getTo()) {
                    if (0 == request.getTo()) {
                        sessionComponent.fail(session, ResponseStatusEnum.SOURCE_LANG_NOT_FOUND);
                        return;
                    }
                    if (!channelsLanguageCache.existLanguage(request.getTo(), TranslatorNameEnum.WANGYOU, TranslationModeEnum.ASR)) {
                        sessionComponent.fail(session, ResponseStatusEnum.SOURCE_LANG_NOT_FOUND);
                        return;
                    }
                }
                TransLangChannels languageModel = channelsLanguageCache.getLanguageModel(request.getFrom(), TranslatorNameEnum.WANGYOU, TranslationModeEnum.ASR);
                if (null == languageModel){
                    sessionComponent.fail(session, ResponseStatusEnum.SOURCE_LANG_NOT_FOUND);
                    return;
                }
                factory.getSubscriber(session.id().asLongText()).start(request, languageModel.getLanguageCode(), languageModel.getVoiceName());
                break;
            }
            case "end": {
                factory.getSubscriber(session.id().asLongText()).end();
                directSeqComponent.remove(request.getSeq());
                break;
            }
            default:
                throw new BusinessException("错误的指令");
        }
//        } catch (ParamsException e) {
//            log.info("参数异常：", e);
//            sessionComponent.fail(session, HttpStatus.BAD_REQUEST, e.getMessage());
//        }
    }

    /**
     * @param sessionId sessionId
     * @param bytes     音频流
     */
    public void doing(String sessionId, byte[] bytes) {
        try {
            factory.getSubscriber(sessionId).send(bytes);
        } catch (Exception e) {
            log.error("系统异常：", e);
        }
    }
}
