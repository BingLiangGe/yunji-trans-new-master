package cn.acheng1314.trans.websoket.v2.service.impl.translate.ats;

import acheng1314.cn.enums.AudioFormatEnum;
import acheng1314.cn.enums.AudioRateEnum;
import acheng1314.cn.util.AudioConvertUtil;
import acheng1314.cn.util.Byte2StringUtil;
import acheng1314.cn.util.Pcm2Wav;
import cn.acheng1314.natives.components.OpusComponent;
import cn.acheng1314.netty.pojo.Session;
import cn.acheng1314.pay.utils.StringUtils;
import cn.acheng1314.trans.dto.WsMessageBindDTO;
import cn.acheng1314.trans.dto.ws.*;
import cn.acheng1314.trans.enums.AsrOrTtsProcessEnum;
import cn.acheng1314.trans.enums.TranslationModeEnum;
import cn.acheng1314.trans.enums.TranslatorNameEnum;
import cn.acheng1314.trans.service.IAsrWrapService;
import cn.acheng1314.trans.translation.common.model.ChannelResponseModel;
import cn.acheng1314.trans.websoket.v2.component.TranslateComponentV2;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @Title: ATS组装服务
 * @Author: X-TAN
 * @Date: 2020/5/14 11:33
 */
@Slf4j
@Service
public class ATSMessageV2Service {

    @Autowired
    private IAsrWrapService asrWrapServiceV2;

    @Autowired
    private TranslateComponentV2 translateComponentV2;

    /**
     * 服务翻译者暂存缓冲区
     */
    private Map<String, Map<TranslationModeEnum, TranslatorNameEnum>> translatorsMap;

    @PostConstruct
    private void init() {
        translatorsMap = new ConcurrentHashMap<>();
    }


    /**
     * 支持ATS逐步处理
     *
     * @param session
     * @param dto
     * @param bindDTO
     */
    public void processMessage(Session session, BaseModel dto, WsMessageBindDTO bindDTO) {
        ATSModel atsModel = JSONObject.parseObject(dto.getData().toString(), ATSModel.class);
        switch (Objects.requireNonNull(AsrOrTtsProcessEnum.getByFlag(atsModel.getFlag()))) {
            case start: {
                asrWrapServiceV2.ready(dto.getSeq());
                Map<TranslationModeEnum, TranslatorNameEnum> translators = initTranslators(dto.getSeq(), atsModel, bindDTO.getDeviceTag());
                log.info("【「ATS」】请求参数 ->"
                                + "【「ATS」】访问用户：{},"
                                + "【「ATS」】预选服务源为：{},"
                                + "【「ATS」】请求参数「ControlDTO」：{}"
                                + "【「ATS」】请求参数「WsMessageBindDTO」：{}",
                        dto.getSeq(), JSON.toJSONString(translators), JSON.toJSONString(dto), JSON.toJSONString(bindDTO));
                break;
            }
            case end: {
                notifyClient(session, dto, atsModel, bindDTO);
                destroyList(dto.getSeq());
                break;
            }
            case doing: {
                if (StringUtils.isBlank(atsModel.getAsrAudioFormat())) {
                    processData(dto.getSeq(), atsModel);
                } else {
                    processThinData(dto.getSeq(), atsModel);
                }
                break;
            }
            default:
                throw new IllegalStateException("不可预知的处理: " + atsModel.getFlag());
        }
    }

    /**
     * 实时解码后处理
     *
     * @param session
     * @param dto
     * @param bindDTO
     */
    private void notifyClient(Session session, BaseModel dto, ATSModel atsModel, WsMessageBindDTO bindDTO) {
        //预先选举好，翻译服务类型，对应支持的翻译者
        Map<TranslationModeEnum, TranslatorNameEnum> translators = translatorsMap.get(dto.getSeq());

        atsModel.setStep(dto.getAction());

        //转码后的内容
        byte[] data = asrWrapServiceV2.readData(dto.getSeq());
        TranslatorNameEnum translatorNameEnum = translators.get(TranslationModeEnum.ASR);
        //如果是谷歌 微软，直接支持OPUS_OGG 直接送
        //不是谷歌微软则转换为PCM
        AudioFormatEnum convertAudioFormat = AudioFormatEnum.getEnum(atsModel.getAsrAudioFormat());
        switch (AudioFormatEnum.getEnum(atsModel.getAsrAudioFormat())) {
            case OPUS_OGG: {
                if (!TranslatorNameEnum.GOOGLE.equals(translatorNameEnum) && !TranslatorNameEnum.MICROSOFT.equals(translatorNameEnum)) {
                    long startTime = System.currentTimeMillis();
                    data = AudioConvertUtil.INSTANCE.formatConvert(data, AudioFormatEnum.OPUS_OGG, AudioFormatEnum.PCM, AudioRateEnum.RATE_16000);
                    log.info("【「ASR」<->「END」】OGG音频转换为PCM耗时 -> {}ms", System.currentTimeMillis() - startTime);
                    convertAudioFormat = AudioFormatEnum.PCM;
                }
                break;
            }
            case WAV: {
                data = Pcm2Wav.wavToPcm(data);
                convertAudioFormat = AudioFormatEnum.PCM;
                break;
            }
            default: {
                convertAudioFormat = AudioFormatEnum.PCM;
                break;
            }
        }
        log.info("【「ATS」<->「ASR」】请求参数 ->"
                        + "【「ATS」<->「ASR」】访问用户：{},"
                        + "【「ATS」<->「ASR」】音频数据长度：{},",
                dto.getSeq(), data != null ? data.length : 0);
        ASRModel asrModel = JSON.parseObject(JSON.toJSONString(atsModel), ASRModel.class);
        //ASR
        ChannelResponseModel asr = translateComponentV2.asr(session, bindDTO, dto, asrModel, data, translatorNameEnum, convertAudioFormat);
        log.info("【「ATS」<->「ASR」<->「END」】翻译服务 ->"
                        + "【「ATS」<->「ASR」】访问用户：{},"
                        + "【「ATS」<->「ASR」】翻译时间：{},"
                        + "【「ATS」<->「ASR」】返回结果：{}",
                dto.getSeq(), asr.getTime(), asr.logData());
        if (Boolean.FALSE.equals(asr.getSuccess())) {
            return;
        }

        //TT
        ChannelResponseModel tt = translateComponentV2.tt(session, bindDTO, dto
                , TTModel.builder(atsModel.getFromId(), atsModel.getToId(), asr.getText())
                , translators.get(TranslationModeEnum.TT)
        );
        log.info("【「ATS」<->「TT」】翻译服务 ->"
                        + "【「ATS」<->「TT」】访问用户：{},"
                        + "【「ATS」<->「TT」】翻译时间：{},"
                        + "【「ATS」<->「TT」】返回结果：{}",
                dto.getSeq(), tt.getTime(), tt.logData());
        if (Boolean.FALSE.equals(tt.getSuccess())) {
            return;
        }

        //TTS
        ChannelResponseModel tts = translateComponentV2.tts(session, bindDTO, dto
                , TTSModel.builder(atsModel.getToId(), tt.getText(), atsModel.getTtsAudioFormat())
                , translators.get(TranslationModeEnum.TTS)
        );
        log.info("【「ATS」<->「TTS」】翻译服务 ->"
                        + "【「ATS」<->「TTS」】访问用户：{},"
                        + "【「ATS」<->「TTS」】翻译时间：{},"
                        + "【「ATS」<->「TTS」】返回结果：{}",
                dto.getSeq(), tts.getTime(), tts.logData());
    }

    /**
     * 处理每一步的数据内容
     *
     * @param dto
     */
    private void processThinData(String tag, ATSModel dto) {
        byte[] bytes = Byte2StringUtil.hexStringToByteArray(dto.getData());
        asrWrapServiceV2.put(tag, bytes);
    }

    /**
     * 处理每一步的数据内容，不压缩
     *
     * @param dto
     */
    private void processData(String tag, ATSModel dto) {
        byte[] bytes = Byte2StringUtil.hexStringToByteArray(dto.getData());
        byte[] decode = OpusComponent.decode(bytes);
        asrWrapServiceV2.put(tag, decode);
    }

    /**
     * 清理缓存数据
     *
     * @param tag
     */
    private void destroyList(String tag) {
        asrWrapServiceV2.clear(tag);
        translatorsMap.remove(tag);
    }

    /**
     * 预先选举好，翻译服务类型，对应支持的翻译者
     *
     * @param tag
     * @param dto
     * @param deviceTag
     */
    private Map<TranslationModeEnum, TranslatorNameEnum> initTranslators(String tag, ATSModel dto, String deviceTag) {
        Map<TranslationModeEnum, TranslatorNameEnum> translators = translateComponentV2.getTranslators(dto.getFromId(), dto.getToId(), deviceTag);
        translatorsMap.put(tag, translators);
        return translators;
    }
}
