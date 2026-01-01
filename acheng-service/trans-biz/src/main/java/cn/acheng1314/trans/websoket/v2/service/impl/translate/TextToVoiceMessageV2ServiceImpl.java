package cn.acheng1314.trans.websoket.v2.service.impl.translate;

import acheng1314.cn.exceptions.BusinessException;
import cn.acheng1314.netty.pojo.Session;
import cn.acheng1314.trans.dto.WsMessageBindDTO;
import cn.acheng1314.trans.dto.ws.BaseModel;
import cn.acheng1314.trans.dto.ws.TTSModel;
import cn.acheng1314.trans.enums.TranslationModeEnum;
import cn.acheng1314.trans.enums.TranslatorNameEnum;
import cn.acheng1314.trans.translation.TranslatorElection;
import cn.acheng1314.trans.websoket.v2.service.IMessageV2Service;
import cn.acheng1314.trans.websoket.v2.service.impl.translate.tts.PlainTextToVoiceMessageV2ServiceImpl;
import cn.acheng1314.trans.websoket.v2.service.impl.translate.tts.WangYouTextToVoiceMessageV2ServiceImpl;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

/**
 * @Title: TTS服务
 * @Author: X-TAN
 * @Date: 2020/5/14 11:33
 */
@Slf4j
@Service
public class TextToVoiceMessageV2ServiceImpl implements IMessageV2Service {

    @Autowired
    private TranslatorElection translatorElection;

    @Autowired
    private PlainTextToVoiceMessageV2ServiceImpl plainTextToVoiceMessageV2Service;

    @Autowired
    private WangYouTextToVoiceMessageV2ServiceImpl wangYouTextToVoiceMessageV2Service;

    @Override
    public void processMessage(Session session, BaseModel dto, WsMessageBindDTO bindDTO) {
        try {
            TTSModel ttsModel = JSONObject.parseObject(dto.getData().toString(), TTSModel.class);
            TranslatorNameEnum translator = translatorElection.election(
                    bindDTO.getDeviceTag()
                    , TranslationModeEnum.TTS
                    , ttsModel.getFromId()
                    , ttsModel.getFromId()
                    , null
                    , StringUtils.isNotBlank(dto.getToken())
            );
            if (TranslatorNameEnum.WANGYOU.equals(translator)) {
                wangYouTextToVoiceMessageV2Service.processMessage(session, dto, bindDTO);
            } else {
                plainTextToVoiceMessageV2Service.processMessage(session, dto, bindDTO, translator);
            }
        } catch (BusinessException e) {
            dto.setMsg("未找到可用的音频合成服务");
            dto.setCode(HttpStatus.NOT_FOUND.value());
            dto.setData(null);
            session.sendText(JSON.toJSONString(dto));
        }
    }
}
