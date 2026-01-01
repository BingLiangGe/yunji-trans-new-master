package cn.acheng1314.trans.websoket.v2.service.impl.translate;

import cn.acheng1314.netty.pojo.Session;
import cn.acheng1314.trans.dto.WsMessageBindDTO;
import cn.acheng1314.trans.dto.ws.ATSModel;
import cn.acheng1314.trans.dto.ws.BaseModel;
import cn.acheng1314.trans.dto.ws.TTSModel;
import cn.acheng1314.trans.enums.TranslationModeEnum;
import cn.acheng1314.trans.translation.common.model.ChannelResponseModel;
import cn.acheng1314.trans.websoket.v2.component.TranslateComponentV2;
import cn.acheng1314.trans.websoket.v2.service.IMessageV2Service;
import cn.acheng1314.trans.websoket.v2.service.impl.translate.ats.ATSMessageV2Service;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @Title: ATS服务路由
 * @Author: X-TAN
 * @Date: 2020/5/14 11:33
 */
@Slf4j
@Service
public class VoiceToVoiceMessageV2ServiceImpl implements IMessageV2Service {

    @Autowired
    private ATSMessageV2Service atsMessageV2Service;

    @Autowired
    private TranslateComponentV2 translateComponentV2;

    @Override
    public void processMessage(Session session, BaseModel baseModel, WsMessageBindDTO bindDTO) {
        ATSModel atsModel = JSONObject.parseObject(baseModel.getData().toString(), ATSModel.class);
        switch (atsModel.getStep()) {
            // TT + TTS 组合服务
            case "trans_tt": {
                translateComponentV2.ts(session, baseModel, bindDTO);
                break;
            }
            // TTS 单独服务
            case "trans_tts": {
                log.info("【「ATS」<->「TTS」】请求参数 -> "
                                + "【「ATS」<->「TTS」】访问用户：{},"
                                + "【「ATS」<->「TTS」】请求参数「ControlDTO」：{}"
                                + "【「ATS」<->「TTS」】请求参数「WsMessageBindDTO」：{}",
                        session.id().asLongText(), JSON.toJSONString(baseModel), JSON.toJSONString(bindDTO));
                ChannelResponseModel tts = translateComponentV2.tts(session, bindDTO, baseModel, TTSModel.builder(atsModel.getFromId(), atsModel.getData(), atsModel.getTtsAudioFormat()), null);
                log.info("【「ATS」<->「TTS」】翻译服务 -> "
                                + "【「ATS」<->「TTS」】访问用户：{},"
                                + "【「ATS」<->「TTS」】翻译时间：{},"
                                + "【「ATS」<->「TTS」】返回结果：{}",
                        session.id().asLongText(), tts.getTime(), tts.logData());
                break;
            }
            //默认 ASR + TT + TTS 组合服务
            default: {
                atsMessageV2Service.processMessage(session, baseModel, bindDTO);
                break;
            }
        }
    }
}
