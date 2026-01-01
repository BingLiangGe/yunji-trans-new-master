package cn.acheng1314.trans.translation.factory;

import acheng1314.cn.exceptions.BusinessException;
import cn.acheng1314.trans.enums.TranslatorNameEnum;
import cn.acheng1314.trans.translation.common.model.ChannelRequestParamsModel;
import cn.acheng1314.trans.translation.common.model.ChannelResponseModel;
import cn.acheng1314.trans.translation.common.model.basics.TranslateChannelRequestModel;
import cn.acheng1314.trans.translation.translate.TranslatorService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.util.HashMap;
import java.util.Map;

/**
 * @Title: 翻译者服务路由
 * @Author: X-TAN
 * @Date: 2020/4/8 17:37
 */
@Component
@Slf4j
public class TranslatorFactory {

    private final Map<TranslatorNameEnum, TranslatorService> map = new HashMap<>(1 << 3);

    @Autowired
    private TranslatorService googleTranslator;
    @Autowired
    private TranslatorService microsoftTranslator;
    @Autowired
    private TranslatorService baiDuTranslator;
    @Autowired
    private TranslatorService youDaoTranslator;
    @Autowired
    private TranslatorService aleFenTranslator;
    @Autowired
    private TranslatorService niuTranslator;

    @PostConstruct
    public void initTranslatorMap() {
        map.put(TranslatorNameEnum.GOOGLE, googleTranslator);
        map.put(TranslatorNameEnum.MICROSOFT, microsoftTranslator);
        map.put(TranslatorNameEnum.BAIDU, baiDuTranslator);
        map.put(TranslatorNameEnum.YOUDAO, youDaoTranslator);
        map.put(TranslatorNameEnum.ALEFEN, aleFenTranslator);
        map.put(TranslatorNameEnum.NIU, niuTranslator);
    }

    /**
     * 根据服务名获取服务
     *
     * @param name
     * @return
     */
    public TranslatorService getTranslator(TranslatorNameEnum name) {
        return map.get(name);
    }

    /**
     * 基础路由服务
     *
     * @param request
     * @return
     */
    public ChannelResponseModel route(TranslateChannelRequestModel request) {
        log.info("翻译服务 -> 路由分发翻译服务，翻译类型：[{}], 翻译服务名：{}, 请求翻译数据：{}", request.getTranslationMode(), request.getTranslatorName(), request.logData());
        try {
            switch (request.getTranslationMode()) {
                case TT:
                    return getTranslator(request.getTranslatorName()).textToText(request, ChannelRequestParamsModel.create());
                case TTS:
                    return getTranslator(request.getTranslatorName()).textToVoice(request, ChannelRequestParamsModel.create());
                case ASR:
                    return getTranslator(request.getTranslatorName()).voiceToText(request, ChannelRequestParamsModel.create());
                default: {
                    throw new BusinessException("翻译服务类型不正确！");
                }
            }
        } catch (BusinessException e) {
            return ChannelResponseModel.fail(request, e.getMessage());
        }
    }
}
