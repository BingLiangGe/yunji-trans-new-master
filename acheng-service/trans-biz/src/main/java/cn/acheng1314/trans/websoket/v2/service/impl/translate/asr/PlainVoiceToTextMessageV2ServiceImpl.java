package cn.acheng1314.trans.websoket.v2.service.impl.translate.asr;

import acheng1314.cn.enums.AudioFormatEnum;
import acheng1314.cn.enums.AudioRateEnum;
import acheng1314.cn.util.AudioConvertUtil;
import acheng1314.cn.util.Byte2StringUtil;
import acheng1314.cn.util.Pcm2Wav;
import cn.acheng1314.natives.components.OpusComponent;
import cn.acheng1314.netty.pojo.Session;
import cn.acheng1314.pay.utils.StringUtils;
import cn.acheng1314.trans.dto.WsMessageBindDTO;
import cn.acheng1314.trans.dto.ws.ASRModel;
import cn.acheng1314.trans.dto.ws.BaseModel;
import cn.acheng1314.trans.enums.AsrOrTtsProcessEnum;
import cn.acheng1314.trans.enums.TranslatorNameEnum;
import cn.acheng1314.trans.service.IAsrWrapService;
import cn.acheng1314.trans.translation.common.model.ChannelResponseModel;
import cn.acheng1314.trans.websoket.v2.component.TranslateComponentV2;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Objects;

/**
 * @Title: ASR服务
 * @Author: X-TAN
 * @Date: 2020/5/14 11:33
 */
@Slf4j
@Service
public class PlainVoiceToTextMessageV2ServiceImpl {

    @Autowired
    private TranslateComponentV2 translateComponentV2;

    @Autowired
    private IAsrWrapService asrWrapServiceV2;


    public void processMessage(Session session, BaseModel baseModel, WsMessageBindDTO bindDTO, TranslatorNameEnum translator) {
        ASRModel asrModel = JSONObject.parseObject(baseModel.getData().toString(), ASRModel.class);
        asrModel.setStep(baseModel.getAction());
        switch (Objects.requireNonNull(AsrOrTtsProcessEnum.getByFlag(asrModel.getFlag()))) {
            case start: {
                asrWrapServiceV2.ready(baseModel.getSeq());
                log.info("【「ASR」<->「START」】请求参数 ->"
                                + "【「ASR」<->「START」】访问用户：{},"
                                + "【「ASR」<->「START」】预选服务源为：{},"
                                + "【「ASR」<->「START」】请求参数「ControlDTO」：{}"
                                + "【「ASR」<->「START」】请求参数「WsMessageBindDTO」：{}",
                        baseModel.getSeq(), translator, JSON.toJSONString(baseModel), JSON.toJSONString(bindDTO));
                break;
            }
            case doing: {
                if (StringUtils.isBlank(asrModel.getAudioFormat())) {
                    processData(baseModel.getSeq(), asrModel);
                } else {
                    processThinData(baseModel.getSeq(), asrModel);
                }
                break;
            }
            case end: {
                notifyClient(session, baseModel, asrModel, bindDTO, translator);
                destroyList(baseModel.getSeq());
                break;
            }
            default: {
                throw new IllegalStateException("不可预知的处理: " + asrModel.getFlag());
            }
        }
    }

    /**
     * 实时解码后处理
     *
     * @param session
     * @param baseModel
     * @param bindDTO
     */
    private void notifyClient(Session session, BaseModel baseModel, ASRModel asrModel, WsMessageBindDTO bindDTO, TranslatorNameEnum translatorNameEnum) {
        //转码后的内容
        byte[] data = asrWrapServiceV2.readData(baseModel.getSeq());
        //如果是谷歌 微软，直接支持OPUS_OGG 直接送
        //不是谷歌微软则转换为PCM
        AudioFormatEnum convertAudioFormat = AudioFormatEnum.getEnum(asrModel.getAudioFormat());
        switch (AudioFormatEnum.getEnum(asrModel.getAudioFormat())) {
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
        log.info("【「ASR」<->「END」】请求参数 ->"
                        + "【「ASR」<->「END」】访问用户：{},"
                        + "【「ASR」<->「END」】音频数据长度：{},"
                        + "【「ASR」<->「END」】请求参数：{}",
                baseModel.getSeq(), data != null ? data.length : 0, JSON.toJSONString(baseModel));
        //识别音频，并且保存识别记录
        //ASR
        ChannelResponseModel asr = translateComponentV2.asr(session, bindDTO, baseModel, asrModel, data, translatorNameEnum, convertAudioFormat);
        log.info("【「ASR」<->「END」】翻译服务 ->"
                        + "【「ASR」<->「END」】访问用户Id：{},"
                        + "【「ASR」<->「END」】翻译时间：{},"
                        + "【「ASR」<->「END」】返回结果：{}",
                baseModel.getSeq(), asr.getTime(), asr.logData());
    }

    /**
     * 清理缓存数据
     *
     * @param opSeq
     */
    private void destroyList(String opSeq) {
        asrWrapServiceV2.clear(opSeq);
    }

    /**
     * 处理每一步的数据内容，压缩
     *
     * @param opSeq
     * @param dto
     */
    private void processThinData(String opSeq, ASRModel dto) {
        byte[] bytes = Byte2StringUtil.hexStringToByteArray(dto.getData());
        asrWrapServiceV2.put(opSeq, bytes);
    }

    /**
     * 处理每一步的数据内容，不压缩
     *
     * @param opSeq
     */
    private void processData(String opSeq, ASRModel asrModel) {
        byte[] bytes = Byte2StringUtil.hexStringToByteArray(asrModel.getData());
        byte[] decode = OpusComponent.decode(bytes);
        asrWrapServiceV2.put(opSeq, decode);
    }


}
