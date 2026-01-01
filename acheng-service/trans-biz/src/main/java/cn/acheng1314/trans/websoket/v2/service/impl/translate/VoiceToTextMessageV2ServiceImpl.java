package cn.acheng1314.trans.websoket.v2.service.impl.translate;

import acheng1314.cn.exceptions.BusinessException;
import cn.acheng1314.netty.pojo.Session;
import cn.acheng1314.pay.utils.StringUtils;
import cn.acheng1314.trans.dto.WsMessageBindDTO;
import cn.acheng1314.trans.dto.ws.ASRModel;
import cn.acheng1314.trans.dto.ws.BaseModel;
import cn.acheng1314.trans.enums.TranslationModeEnum;
import cn.acheng1314.trans.enums.TranslatorNameEnum;
import cn.acheng1314.trans.translation.TranslatorElection;
import cn.acheng1314.trans.websoket.v2.service.IMessageV2Service;
import cn.acheng1314.trans.websoket.v2.service.impl.translate.asr.PlainVoiceToTextMessageV2ServiceImpl;
import cn.acheng1314.trans.websoket.v2.service.impl.translate.asr.WangYouVoiceToTextMessageV2ServiceImpl;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

@Service
@Slf4j
public class VoiceToTextMessageV2ServiceImpl implements IMessageV2Service {

    @Autowired
    private TranslatorElection translatorElection;

    /**
     * asr预先选举翻译者缓冲区
     */
    private final LoadingCache<String, TranslatorNameEnum> translatorMap = CacheBuilder.newBuilder()
            .maximumSize(4096)
            .expireAfterAccess(30, TimeUnit.SECONDS)
            .build(new CacheLoader<String, TranslatorNameEnum>() {
                @Override
                public TranslatorNameEnum load(String key) throws Exception {
                    return null;
                }
            });

    @Autowired
    private WangYouVoiceToTextMessageV2ServiceImpl wsVoiceToTextMessageV2Service;

    @Autowired
    private PlainVoiceToTextMessageV2ServiceImpl plainVoiceToTextMessageV2Service;


    @Override
    public void processMessage(Session session, BaseModel dto, WsMessageBindDTO bindDTO) {
        try {
            TranslatorNameEnum translatorName = translatorMap.getIfPresent(dto.getSeq());
            ASRModel asrModel = JSONObject.parseObject(dto.getData().toString(), ASRModel.class);
            if (null == translatorName) {
                translatorName = initTranslator(dto.getSeq(), asrModel, bindDTO.getDeviceTag(), StringUtils.isNotBlank(dto.getToken()));
            }
            //如果是最后一个请求则回收翻译者
            if (endFlag.equals(asrModel.getFlag())) {
                translatorMap.invalidate(dto.getSeq());
            }
            if (TranslatorNameEnum.WANGYOU.equals(translatorName)) {
                wsVoiceToTextMessageV2Service.processMessage(session, dto, bindDTO, translatorName);
            } else {
                plainVoiceToTextMessageV2Service.processMessage(session, dto, bindDTO, translatorName);
            }
        } catch (BusinessException e) {
            dto.setMsg("未找到对应的语音识别服务");
            dto.setCode(HttpStatus.NOT_FOUND.value());
            dto.setData(null);
            session.sendText(JSON.toJSONString(dto));
        }
    }

    /**
     * 在音频传输的过程中去获取翻译服务源
     *
     * @param opSeq
     */
    private TranslatorNameEnum initTranslator(String opSeq, ASRModel asrModel, String deviceTag, Boolean hasToken) {
        TranslatorNameEnum election = translatorElection.election(deviceTag, TranslationModeEnum.ASR, asrModel.getFromId(), asrModel.getFromId(), null, hasToken);
        translatorMap.put(opSeq, election);
        return election;
    }

}
