package cn.acheng1314.trans.websoket.v2.component;

import acheng1314.cn.enums.AudioFormatEnum;
import acheng1314.cn.model.ResponseWrap;
import acheng1314.cn.util.PcmMp3;
import cn.acheng1314.aliyun.OSSClient;
import cn.acheng1314.aliyun.OSSClientFactory;
import cn.acheng1314.aliyun.enums.OSSBucketEnum;
import cn.acheng1314.aliyun.enums.OSSYunJiSpeechFolderEnum;
import cn.acheng1314.baidu.utils.MD5;
import cn.acheng1314.device.dto.GetDeviceByTagDTO;
import cn.acheng1314.device.entity.Device;
import cn.acheng1314.device.feign.RemoteDeviceApi;
import cn.acheng1314.natives.components.OpusComponent;
import cn.acheng1314.natives.listener.OpusListener;
import cn.acheng1314.netty.pojo.Session;
import cn.acheng1314.pay.utils.StringUtils;
import cn.acheng1314.trans.cache.ChannelASRPreheatTimeCache;
import cn.acheng1314.trans.cache.ChannelCache;
import cn.acheng1314.trans.cache.OssEndpointUrlCache;
import cn.acheng1314.trans.cache.WebSocketServerCache;
import cn.acheng1314.trans.dto.WsMessageBindDTO;
import cn.acheng1314.trans.dto.ws.*;
import cn.acheng1314.trans.entity.TransChannel;
import cn.acheng1314.trans.entity.TransOssFile;
import cn.acheng1314.trans.enums.TranslationModeEnum;
import cn.acheng1314.trans.enums.TranslatorNameEnum;
import cn.acheng1314.trans.enums.WebSocketServerEnum;
import cn.acheng1314.trans.service.ITransOssFileService;
import cn.acheng1314.trans.translation.TranslatorElection;
import cn.acheng1314.trans.translation.common.enums.TTSGenderEnum;
import cn.acheng1314.trans.translation.common.model.ChannelResponseModel;
import cn.acheng1314.trans.translation.common.model.basics.TranslateRequestModel;
import cn.acheng1314.trans.websoket.v2.service.IMessageV2Service;
import acheng1314.cn.util.WavUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import net.labymod.opus.OpusCodec;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.Map;

/**
 * @Title: 翻译服务拓展组件类
 * @Author: X-TAN
 * @Date: 2020/5/14 11:33
 */
@Slf4j
@Component
public class TranslateComponentV2 {

    @Autowired
    private TranslatorElection translatorElection;

    @Autowired
    private ChannelCache channelCache;

    @Autowired
    private ASRComponentV2 asrComponentV2;

    @Autowired
    private BaseComponentV2 baseComponentV2;

    @Autowired
    private ChannelASRPreheatTimeCache channelASRPreheatTimeCache;

    @Autowired
    private OssEndpointUrlCache ossEndpointUrlCache;

    @Autowired
    private ITransOssFileService transOssFileService;

    @Autowired
    private WebSocketServerCache webSocketServerCache;

    @Autowired
    private RemoteDeviceApi remoteDeviceApi;

    /**
     * ASR服务组件
     *
     * @param translatorName 翻译者 可空，如果没有传入会自己去寻找支持该翻译的翻译者
     * @return
     */
    public ChannelResponseModel asr(Session session, WsMessageBindDTO bindDTO, BaseModel baseServerModel, ASRModel asrModel, byte[] voice, TranslatorNameEnum translatorName, AudioFormatEnum convertAudioFormat) {
        //构建翻译请求参数
        TranslateRequestModel request = baseComponentV2.getTranslatorRequest(bindDTO.getIp(), bindDTO.getDeviceTag(), baseServerModel.getSeq(), asrModel.getFromId(), null, translatorName)
                .toBuilder()
                .translationMode(TranslationModeEnum.ASR)
                .data(voice)
                .audioFormat(convertAudioFormat)
                .build();

        //在执行过程中推送的步骤标记
        asrModel.setStep(webSocketServerCache.getServer(WebSocketServerEnum.asr));

        //asr请求翻译
        ChannelResponseModel response = baseComponentV2.translate(request);

        // 是否翻译成功，如果翻译不成功则去其他支持该语种的渠道进行翻译
        //asrComponentV2.asrAlternative(baseServerModel.getSeq(), request, response, asrModel, bindDTO);

        //翻译记录异步保存
        String logId = baseComponentV2.saveBasicsLog(bindDTO.getIp(), baseServerModel.getSeq(), request, response, response.getTime());

        //如果返回成功结果
        if (Boolean.TRUE.equals(response.getSuccess())) {
            //异步延长预热时间
            channelASRPreheatTimeCache.expire(translatorName, TranslationModeEnum.ASR, request.getSourcesLanguageId());
            //异步保存文件
            baseComponentV2.saveVoice(voice, request.getDeviceTag(), logId, TranslationModeEnum.ASR, convertAudioFormat);
            asrModel.setData(response.getText().replaceAll("&#39;", "'"));
        } else {
            asrModel.setData(null);
            baseServerModel.setCode(HttpStatus.NOT_FOUND.value());
        }
        baseServerModel.setData(asrModel);
        //推送消息
        session.sendText(JSONObject.toJSONString(baseServerModel));
        return response;
    }

    /**
     * TT服务组件
     *
     * @param ttModel
     * @param translatorName 翻译者 可空，如果没有传入会自己去寻找支持该翻译的翻译者
     * @return
     */
    public ChannelResponseModel tt(Session session, WsMessageBindDTO bindDTO, BaseModel baseServerModel, TTModel ttModel, TranslatorNameEnum translatorName) {
        //构建翻译请求参数
        TranslateRequestModel request = baseComponentV2.getTranslatorRequest(bindDTO.getIp(), bindDTO.getDeviceTag(), baseServerModel.getSeq(), ttModel.getFromId(), ttModel.getToId(), translatorName)
                .toBuilder()
                .translationMode(TranslationModeEnum.TT)
                .data(ttModel.getData())
                .build();

        //在执行过程中推送的步骤标记
        ttModel.setStep(webSocketServerCache.getServer(WebSocketServerEnum.tt));
        //TT请求翻译
        ChannelResponseModel response = baseComponentV2.translate(request);
        //推送消息
        if (Boolean.TRUE.equals(response.getSuccess())) {
            ttModel.setData(response.getText().replaceAll("&#39;", "'"));
        } else {
            ttModel.setData(null);
            baseServerModel.setCode(HttpStatus.NOT_FOUND.value());
        }
        baseServerModel.setData(ttModel);
        session.sendText(JSONObject.toJSONString(baseServerModel));
        //保存日志
        baseComponentV2.saveBasicsLog(bindDTO.getIp(), baseServerModel.getSeq(), request, response, response.getTime());
        return response;
    }

    /**
     * TTS服务组件
     *
     * @param session        用户session
     * @param baseModel      消息传递实体
     * @param ttsUrlModel    消息实体
     * @param translatorName 翻译者 【可空】，如果没有传入会自己去寻找支持该翻译的翻译者
     * @return
     */
    public ChannelResponseModel ttsUrl(Session session, WsMessageBindDTO bindDTO, BaseModel baseModel, TTSUrlModel ttsUrlModel, TranslatorNameEnum translatorName) {
        TTSUrlModel urlModel = new TTSUrlModel();
        urlModel.setFlag(IMessageV2Service.startFlag);
        baseModel.setData(urlModel);
        session.sendText(JSONObject.toJSONString(baseModel));
        //如果未传入默认值，设置tts默认值
        if (null == ttsUrlModel.getIsCompress()) ttsUrlModel.setIsCompress(Boolean.FALSE);
        if (StringUtils.isBlank(ttsUrlModel.getGender())) ttsUrlModel.setGender(TTSGenderEnum.WOMAN.name());
        if (StringUtils.isBlank(ttsUrlModel.getAudioFormat()))
            ttsUrlModel.setAudioFormat(AudioFormatEnum.WAV.getValue());
        ttsUrlModel.setStep(webSocketServerCache.getServer(WebSocketServerEnum.tts));
        TransOssFile transOssFile;
        String prefix = String.format("%d-%s", ttsUrlModel.getFromId(), MD5.MD5Encode(ttsUrlModel.getData()));
        if (ttsUrlModel.getAudioFormat() == null) {
            transOssFile = transOssFileService.getOssFile(prefix);
        } else {
            String suffix = AudioFormatEnum.OPUS_OGG.equals(AudioFormatEnum.getEnum(ttsUrlModel.getAudioFormat())) ? "ogg" : AudioFormatEnum.getEnum(ttsUrlModel.getAudioFormat()).getValue();
            transOssFile = transOssFileService.getOssFile(prefix, suffix);
        }
        if (transOssFile != null) {
            //直接返回oss文件地址
            baseModel.setCode(HttpStatus.OK.value());
            ttsUrlModel.setData(transOssFile.getFileUrl());
            ttsUrlModel.setFlag(IMessageV2Service.endFlag);
            baseModel.setData(ttsUrlModel);
            session.sendText(JSONObject.toJSONString(baseModel));
            ChannelResponseModel responseModel = new ChannelResponseModel();
            responseModel.setSuccess(true);
            responseModel.setText(transOssFile.getFileUrl());
            responseModel.setVoice(new byte[0]);
            responseModel.setMode(TranslationModeEnum.TTS);
            //保存日志
            TranslateRequestModel request = TranslateRequestModel.builder()
                    .data(ttsUrlModel.getData())
                    .sourcesLanguageId(ttsUrlModel.getFromId())
                    .targetLanguageId(ttsUrlModel.getFromId())
                    .deviceTag(bindDTO.getDeviceTag())
                    .build();
            baseComponentV2.saveBasicsLog(bindDTO.getIp(), baseModel.getSeq(), request, responseModel, 0);
            return responseModel;
        }
        //构建翻译请求参数
        TranslateRequestModel request = baseComponentV2.getTranslatorRequest(bindDTO.getIp(), bindDTO.getDeviceTag(), baseModel.getSeq(), ttsUrlModel.getFromId(), null, translatorName)
                .toBuilder()
                .ttsGender(TTSGenderEnum.getTTSGenderEnum(ttsUrlModel.getGender()))
                .translationMode(TranslationModeEnum.TTS)
                .audioFormat(AudioFormatEnum.getEnum(ttsUrlModel.getAudioFormat()))
                .data(ttsUrlModel.getData())
                .build();

        //TTS请求翻译
        ChannelResponseModel response = baseComponentV2.translate(request);

        //保存日志
        String logId = baseComponentV2.saveBasicsLog(bindDTO.getIp(), baseModel.getSeq(), request, response, response.getTime());
        //检查翻译结果，并且通知前端
        if (Boolean.TRUE.equals(response.getSuccess())) {
            ResponseWrap<Device> deviceByTag = remoteDeviceApi.getDeviceByTag(GetDeviceByTagDTO.builder().deviceTag(bindDTO.getDeviceTag()).build());
            //获取oss区域地址
            String ossUrl = ossEndpointUrlCache.getOssUrl(deviceByTag.getData().getRegionId().toString());
            OSSClient ossClient = OSSClientFactory.getOSSClient(session.channel().id().asLongText());
            TransChannel transChannel = channelCache.getTransChannel(response.getTranslatorName());
            String suffix = AudioFormatEnum.OPUS_OGG.equals(response.getAudioFormatEnum()) ? "ogg" : response.getAudioFormatEnum().getValue();
            byte[] voice = response.getVoice();

            //将pcm转为wav，链接打开直接可以播放
            if (response.getAudioFormatEnum().equals(AudioFormatEnum.PCM)) {
                voice = WavUtil.buildWav(voice, transChannel.getTtsAudioRate());
                suffix = AudioFormatEnum.WAV.getValue();
            }

            String fileUrl = getFileUrl(ossUrl, OSSYunJiSpeechFolderEnum.VOICE_TTS, OSSBucketEnum.YJ_SPEECH_HK, prefix.concat(".").concat(suffix));
            //为了更快的访问，改为异步方法
            baseComponentV2.saveVoice(
                    voice
                    , request.getDeviceTag()
                    , logId
                    , TranslationModeEnum.TTS
                    , prefix
                    , suffix
                    , ossClient
            );
            baseComponentV2.setTTSAudioInfo(transChannel.getTtsAudioFormat(), transChannel.getTtsAudioRate(), ttsUrlModel);
            urlModel = new TTSUrlModel();
            urlModel.setData(fileUrl);
            urlModel.setFlag(IMessageV2Service.endFlag);
            baseModel.setData(urlModel);
        } else {
            baseModel.setCode(HttpStatus.BAD_REQUEST.value());
            ttsUrlModel.setData(null);
            baseModel.setData(ttsUrlModel);
        }
        session.sendText(JSONObject.toJSONString(baseModel));
        return response;
    }

    /**
     * TTS服务组件
     *
     * @param session        用户session
     * @param baseModel      消息传递实体
     * @param ttsModel       消息实体
     * @param translatorName 翻译者 【可空】，如果没有传入会自己去寻找支持该翻译的翻译者
     * @return
     */
    public ChannelResponseModel tts(Session session, WsMessageBindDTO bindDTO, BaseModel baseModel, TTSModel ttsModel, TranslatorNameEnum translatorName) {
        //如果未传入默认值，设置tts默认值
        if (null == ttsModel.getIsCompress()) ttsModel.setIsCompress(Boolean.FALSE);
        if (StringUtils.isBlank(ttsModel.getGender())) ttsModel.setGender(TTSGenderEnum.WOMAN.name());
        if (StringUtils.isBlank(ttsModel.getAudioFormat())) ttsModel.setAudioFormat(AudioFormatEnum.WAV.getValue());
        //标记推送步骤
        ttsModel.setStep(webSocketServerCache.getServer(WebSocketServerEnum.tts));
        //构建翻译请求参数
        TranslateRequestModel request = baseComponentV2.getTranslatorRequest(bindDTO.getIp(), bindDTO.getDeviceTag(), baseModel.getSeq(), ttsModel.getFromId(), null, translatorName)
                .toBuilder()
                .ttsGender(TTSGenderEnum.getTTSGenderEnum(ttsModel.getGender()))
                .translationMode(TranslationModeEnum.TTS)
                .audioFormat(AudioFormatEnum.getEnum(ttsModel.getAudioFormat()))
                .data(ttsModel.getData())
                .build();
        //TTS请求翻译
        ChannelResponseModel response = baseComponentV2.translate(request);

        //保存日志
        String logId = baseComponentV2.saveBasicsLog(bindDTO.getIp(), baseModel.getSeq(), request, response, response.getTime());
        //检查翻译结果，并且通知前端
        if (Boolean.TRUE.equals(response.getSuccess())) {
            TransChannel transChannel = channelCache.getTransChannel(response.getTranslatorName());
            //异步TTS音频保存文件
            baseComponentV2.saveVoice(
                    response.getVoice()
                    , request.getDeviceTag()
                    , logId
                    , TranslationModeEnum.TTS
                    , AudioFormatEnum.getEnum(transChannel.getTtsAudioFormat())
            );

            if (AudioFormatEnum.MP3.equals(AudioFormatEnum.getEnum(transChannel.getTtsAudioFormat()))){
                response.setVoice(PcmMp3.mp3ToPcm(response.getVoice()));
                response.setAudioFormatEnum(AudioFormatEnum.PCM);
            }

            baseComponentV2.setTTSAudioInfo(transChannel.getTtsAudioFormat(), transChannel.getTtsAudioRate(), ttsModel);
            OpusComponent.notify(response.getVoice(), baseComponentV2.ttsOpusListener(session, baseModel, ttsModel), ttsModel.getIsCompress());
        } else {
            baseModel.setCode(HttpStatus.BAD_REQUEST.value());
            ttsModel.setData(null);
            baseModel.setData(ttsModel);
            session.sendText(JSONObject.toJSONString(baseModel));
        }
        return response;
    }

    /**
     * 文本转翻译文本 + 文本转语音组合服务
     *
     * @param session   用户session
     * @param baseModel 消息实体
     * @return
     */
    public ChannelResponseModel ts(Session session, BaseModel baseModel, WsMessageBindDTO bindDTO) {
        ATSModel atsModel = JSONObject.parseObject(baseModel.getData().toString(), ATSModel.class);
        TTModel ttModel = new TTModel();
        BeanUtils.copyProperties(atsModel, ttModel);
        log.info("【「TS」】请求参数 ->"
                        + "【「TS」】访问用户：{},"
                        + "【「TS」】请求参数「ControlDTO」：{}"
                        + "【「TS」】请求参数「WsMessageBindDTO」：{}",
                session.id().asLongText(), JSON.toJSONString(baseModel), JSON.toJSONString(bindDTO));
        //TT
        ChannelResponseModel tt = tt(session, bindDTO, baseModel, ttModel, null);
        log.info("【「TS」<->「TT」】翻译服务 ->"
                        + " 【「TS」<->「TT」】访问用户：{},"
                        + " 【「TS」<->「TT」】翻译时间：{},"
                        + " 【「TS」<->「TT」】返回结果：{}",
                session.id().asLongText(),
                tt.getTime(),
                tt.logData());

        if (Boolean.FALSE.equals(tt.getSuccess())) {
            return tt;
        }
        //TTS
        ChannelResponseModel tts = tts(session, bindDTO, baseModel, TTSModel.builder(ttModel.getToId(), tt.getText(), atsModel.getTtsAudioFormat()), null);
        log.info("【「TS」<->「TTS」】翻译服务 ->"
                        + " 【「TS」<->「TTS」】访问用户：{},"
                        + " 【「TS」<->「TTS」】翻译时间：{},"
                        + " 【「TS」<->「TTS」】返回结果：{}",
                session.id().asLongText(),
                tts.getTime(),
                tts.logData());
        //将tt返回的翻译结果，也添加到返回结果中
        tts.setText(tt.getText());
        return tts;
    }

    /**
     * 在音频传输的过程中去获取支持该翻译请求的翻译通道
     * (获取单个)
     *
     * @param asrModel 消息实体
     */
    public TranslatorNameEnum getTranslator(ASRModel asrModel, String deviceTag, TranslationModeEnum mode) {
        return translatorElection.election(deviceTag, mode, asrModel.getFromId(), asrModel.getFromId(), null);
    }

    /**
     * 在音频传输的过程中去获取支持该翻译请求的翻译通道
     * (获取多个)
     */
    public Map<TranslationModeEnum, TranslatorNameEnum> getTranslators(Integer fromId, Integer toId, String deviceTag) {
        return translatorElection.getTranslators(deviceTag, fromId, toId);
    }

    private String getFileUrl(String endpoint, OSSYunJiSpeechFolderEnum folderEnum, OSSBucketEnum bucketEnum, String fileName) {
        endpoint = endpoint.replace("http://", "");
        //bucket+区域+文件夹+文件名
        return "http://".concat(bucketEnum.getName()).concat(".").concat(endpoint).concat("/").concat(folderEnum.getName()).concat(fileName);
    }

    private void notifyVoiceByUrl(byte[] bytes, OpusListener listener, Boolean isCompress) {
        ByteArrayInputStream input = new ByteArrayInputStream(bytes);
        OpusCodec codec = OpusCodec.createDefault();

        byte[] data = new byte[1024];

        if (Boolean.TRUE.equals(isCompress)) {
            data = new byte[codec.getChannels() * codec.getFrameSize() * 2];
        }

        int len = 0;

        listener.start();

        try {
            while ((len = input.read(data)) != -1) {
                if (Boolean.TRUE.equals(isCompress)) {
                    byte[] decoded = codec.encodeFrame(data);
                    listener.doing(decoded);
                } else {
                    listener.doing(data);
                }
            }
        } catch (IOException e) {
            log.info("opus编码 -> 编码异常：", e);
        }

        listener.end();

        codec.destroy();
    }

//    private byte[] convertByte(byte[] bytes, AudioFormatEnum responseEnum, AudioFormatEnum requestEnum){
//        if (responseEnum == requestEnum){
//            return bytes;
//        }
//        switch (responseEnum){
//            case MP3:
//                return PcmMp3.mp3ToPcm(bytes);
//            case PCM:
//                return null;
//            case WAV:
//                return null;
//            case OPUS:
//                return null;
//            case OPUS_OGG:
//                return null;
//            default:
//                return null;
//        }
//    }
}
