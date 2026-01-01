package cn.acheng1314.trans.websoket.v2.component;

import acheng1314.cn.enums.AudioFormatEnum;
import acheng1314.cn.enums.AudioRateEnum;
import acheng1314.cn.util.Byte2StringUtil;
import acheng1314.cn.util.Pcm2Wav;
import acheng1314.cn.util.SnowFlake;
import acheng1314.cn.util.StringUtils;
import cn.acheng1314.aliyun.OSSClient;
import cn.acheng1314.aliyun.enums.OSSBucketEnum;
import cn.acheng1314.aliyun.enums.OSSYunJiSpeechFolderEnum;
import cn.acheng1314.aliyun.model.OSSUrlGetRequestParams;
import cn.acheng1314.device.dto.GetDeviceByTagDTO;
import cn.acheng1314.device.entity.Device;
import cn.acheng1314.device.feign.RemoteDeviceApi;
import cn.acheng1314.natives.listener.OpusListener;
import cn.acheng1314.netty.pojo.Session;
import cn.acheng1314.region.dto.GetRegionDTO;
import cn.acheng1314.region.feign.RemoteProviderApi;
import cn.acheng1314.region.vo.ServiceProviderVO;
import cn.acheng1314.trans.cache.ChannelCache;
import cn.acheng1314.trans.cache.WebSocketServerCache;
import cn.acheng1314.trans.dto.TransLogDTO;
import cn.acheng1314.trans.dto.ws.BaseModel;
import cn.acheng1314.trans.dto.ws.TTSModel;
import cn.acheng1314.trans.dto.ws.TTSUrlModel;
import cn.acheng1314.trans.entity.TransAsrLog;
import cn.acheng1314.trans.entity.TransOssFile;
import cn.acheng1314.trans.entity.TransTtsLog;
import cn.acheng1314.trans.enums.TranslationModeEnum;
import cn.acheng1314.trans.enums.TranslatorNameEnum;
import cn.acheng1314.trans.service.ITransAsrLogService;
import cn.acheng1314.trans.service.ITransOssFileService;
import cn.acheng1314.trans.service.ITransTtsLogService;
import cn.acheng1314.trans.service.ItransLogService;
import cn.acheng1314.trans.translation.Translator;
import cn.acheng1314.trans.translation.common.model.ChannelResponseModel;
import cn.acheng1314.trans.translation.common.model.basics.TranslateRequestModel;
import cn.acheng1314.trans.websoket.v2.service.IMessageV2Service;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import java.io.ByteArrayInputStream;
import java.util.UUID;

/**
 * @Title: 翻译服务基础组件类
 * @Author: X-TAN
 * @Date: 2020/5/14 11:33
 */
@Slf4j
@Component
public class BaseComponentV2 {

    @Autowired
    private ChannelCache channelCache;

    @Autowired
    private ItransLogService itransLogService;

    @Autowired
    private Translator translator;

    @Autowired
    private ITransAsrLogService transAsrLogService;

    @Autowired
    private ITransTtsLogService transTtsLogService;

    @Autowired
    private RemoteDeviceApi remoteDeviceApi;

    @Autowired
    private RemoteProviderApi remoteProviderApi;

    @Autowired
    private ITransOssFileService transOssFileService;

    @Autowired
    private WebSocketServerCache webSocketServerCache;

    /**
     * 发送翻译请求，并且保存翻译记录
     *
     * @param request 翻译请求参数
     * @return
     */
    public ChannelResponseModel translate(TranslateRequestModel request) {
        //发起翻译请求
        long startTime = System.currentTimeMillis();
        ChannelResponseModel response = translator.translate(request);
        long endTime = System.currentTimeMillis() - startTime;
        return response.toBuilder().time(endTime).build();
    }

    /**
     * 初始化通道请求数据
     *
     * @param ip 翻译机请求的IP地址
     * @return
     */
    public TranslateRequestModel getTranslatorRequest(String ip, String deviceTag, String tag, Integer fromId, Integer toId, TranslatorNameEnum translatorName) {
        return TranslateRequestModel.builder()
                .ip(ip)
                .seq(tag)
                .sourcesLanguageId(fromId)
                .targetLanguageId(null == toId ? fromId : toId)
                .deviceTag(deviceTag)
                .translator(translatorName)
                .requestId(SnowFlake.nextId() + "")
                .build();
    }


    /**
     * TTS返回音频采样率与音频格式
     *
     * @param ttsAudioFormat tts音频格式
     * @param ttsAudioRate   tts音频采样率
     * @param dto            返回对象
     */
    public void setTTSAudioInfo(String ttsAudioFormat, Integer ttsAudioRate, TTSModel dto) {
        //如果是mp3音频，则不进行音频压缩
        if (AudioFormatEnum.MP3.getValue().equals(ttsAudioFormat)) {
            dto.setIsCompress(Boolean.FALSE);
        }
        //设置tts返回的音频格式
        dto.setAudioFormat(ttsAudioFormat);
        dto.setAudioRate(ttsAudioRate);
    }
    /**
     * TTS返回音频采样率与音频格式
     *
     * @param ttsAudioFormat tts音频格式
     * @param ttsAudioRate   tts音频采样率
     * @param dto            返回对象
     */
    public void setTTSAudioInfo(String ttsAudioFormat, Integer ttsAudioRate, TTSUrlModel dto) {
        //如果是mp3音频，则不进行音频压缩
        if (AudioFormatEnum.MP3.getValue().equals(ttsAudioFormat)) {
            dto.setIsCompress(Boolean.FALSE);
        }
        //设置tts返回的音频格式
        dto.setAudioFormat(ttsAudioFormat);
        dto.setAudioRate(ttsAudioRate);
    }

    /**
     * 创建一个OPUSListener
     *
     * @param session 用户session
     * @param dto     消息实体
     * @return
     */
    public OpusListener ttsOpusListener(Session session, BaseModel dto, TTSModel ttsServerModel) {
        return new OpusListener() {
            @Override
            public void start() {
                ttsServerModel.setFlag(IMessageV2Service.startFlag);
                ttsServerModel.setData(null);
                dto.setData(ttsServerModel);
                session.sendText(JSONObject.toJSONString(dto));
                log.debug("翻译服务 -> ws实时tts开始处理");
            }

            @SneakyThrows
            @Override
            public void doing(byte[] bytes) {
                ttsServerModel.setFlag(IMessageV2Service.doingFlag);
                ttsServerModel.setData(Byte2StringUtil.byteArrayToHexString(bytes));
                dto.setData(ttsServerModel);
                session.sendText(JSONObject.toJSONString(dto));
            }

            @Override
            public void end() {
                ttsServerModel.setFlag(IMessageV2Service.endFlag);
                ttsServerModel.setData(null);
                dto.setData(ttsServerModel);
                session.sendText(JSONObject.toJSONString(dto));
                log.debug("翻译服务 -> ws实时tts结束处理");
            }
        };
    }

    /**
     * 保存翻译记录
     *
     * @param ip       ip
     * @param seq      时间戳
     * @param request  翻译请求参数
     * @param response 翻译返回结果
     * @param time     翻译耗时
     * @return
     */
    public String saveBasicsLog(String ip, String seq, TranslateRequestModel request, ChannelResponseModel response, long time) {
        TransLogDTO transLogDTO = buildTransLogDTO(ip
                , seq
                , request.getSourcesLanguageId().longValue()
                , request.getTargetLanguageId().longValue()
                , request.getDeviceTag()
                , response.getTranslatorName()
                , time);

        switch (response.getMode()) {
            case TT:
                transLogDTO.setContent(request.getData().toString());
                transLogDTO.setResult(response.getText());
                itransLogService.translateLog(transLogDTO);
                break;
            case ASR:
                transLogDTO.setResult(response.getText());
                itransLogService.asrLog(transLogDTO);
                break;
            case TTS:
                transLogDTO.setContent(request.getData().toString());
                transLogDTO.setResult(response.getText());
                itransLogService.ttsLog(transLogDTO);
                break;
        }
        return transLogDTO.getId();
    }

    /**
     * 翻译记录日志基本封装
     *
     * @param ip             ip地址
     * @param seq            时间戳
     * @param fromId         源语言id
     * @param toId           目标语言id
     * @param deviceTag      设备编号
     * @param translatorName 翻译通道
     * @param time           翻译时间
     * @return
     */
    private TransLogDTO buildTransLogDTO(String ip, String seq, Long fromId, Long toId, String deviceTag, TranslatorNameEnum translatorName, long time) {
        TransLogDTO transLogDTO = new TransLogDTO();
        transLogDTO.setId(UUID.randomUUID().toString().replaceAll("-", ""));
        transLogDTO.setIp(ip);
        transLogDTO.setTime(time);
        transLogDTO.setFromId(fromId);
        transLogDTO.setToId(toId);
        transLogDTO.setDeviceId(deviceTag);
        transLogDTO.setSeq(seq);
        if (translatorName == null){
            transLogDTO.setChannelId(0L);
        }else {
            transLogDTO.setChannelId(channelCache.getChannel(translatorName).longValue());
        }
        return transLogDTO;
    }

    /**
     * ASR,TTS异步保存音频文件
     *
     * @param voice     文件本体
     * @param deviceTag 设备编号
     * @param logId     保存的翻译记录id
     */
    @Async
    @SneakyThrows
    public void saveVoice(byte[] voice, String deviceTag, String logId, TranslationModeEnum mode, AudioFormatEnum audioFormat) {
        log.info("【「{}」】开始上传音频文件 -> 设备编号为：{}, 音频长度为：{}, 保存的日志id为：{}", mode, deviceTag, voice.length, logId);
        //获取服务商提供的OSS地址
        Device device = remoteDeviceApi.getDeviceByTag(GetDeviceByTagDTO.builder().deviceTag(deviceTag).build()).getData();
        ServiceProviderVO providerVO = remoteProviderApi.getProviderByRegionId(GetRegionDTO.builder().regionId(device.getRegionId()).build()).getData();
        OSSClient ossClient = OSSClient.Builder(OSSBucketEnum.YJ_SPEECH_HK, providerVO.getOss());

        AudioFormatEnum formatEnum = AudioFormatEnum.PCM.equals(audioFormat) ? AudioFormatEnum.WAV : audioFormat;
        String key = String.format("%s_%d.%s", formatEnum.getValue(), SnowFlake.nextId(), AudioFormatEnum.OPUS_OGG.equals(formatEnum) ? "ogg" : formatEnum.getValue());

        String url = null;
        if (TranslationModeEnum.ASR.equals(mode)) {
            //如果是PCM 转换为通用播放音频 WAV
            if (AudioFormatEnum.PCM.equals(audioFormat)) {
                voice = Pcm2Wav.parse(voice, AudioRateEnum.RATE_16000.getRate());
            }
            url = ossClient
                    .put(OSSYunJiSpeechFolderEnum.VOICE_ASR, key, new ByteArrayInputStream(voice))
                    .url(OSSUrlGetRequestParams.builder()
                            .folder(OSSYunJiSpeechFolderEnum.VOICE_ASR)
                            .key(key)
                            .build());
            transAsrLogService.update(Wrappers.<TransAsrLog>lambdaUpdate().set(TransAsrLog::getContent, url).eq(TransAsrLog::getId, logId));
        } else if (TranslationModeEnum.TTS.equals(mode)) {
            url = ossClient.put(OSSYunJiSpeechFolderEnum.VOICE_TTS, key, new ByteArrayInputStream(voice))
                    .url(OSSUrlGetRequestParams.builder()
                            .folder(OSSYunJiSpeechFolderEnum.VOICE_TTS)
                            .key(key)
                            .build());
            transTtsLogService.update(Wrappers.<TransTtsLog>lambdaUpdate().set(TransTtsLog::getResult, url).eq(TransTtsLog::getId, logId));
        }
        ossClient.shutDown();
        log.info("【「{}」】上传音频文件完成 -> 设备编号为：{}, 音频长度为：{}, 保存的日志id为：{}, oss访问地址为：{}", mode, deviceTag, voice.length, logId, url);
    }

    /**
     * TTS异步保存音频文件
     *
     * @param voice     文件本体
     * @param deviceTag 设备编号
     * @param logId     保存的翻译记录id
     */
    @Async
    @SneakyThrows
    public void saveVoice(byte[] voice, String deviceTag, String logId, TranslationModeEnum mode, String prefix, String suffix, OSSClient ossClient) {
        log.info("【「{}」】开始上传音频文件 -> 设备编号为：{}, 音频长度为：{}, 保存的日志id为：{}", mode, deviceTag, voice.length, logId);
        String fileName = prefix.concat(".").concat(suffix);
        String fileUrl = ossClient.put(OSSYunJiSpeechFolderEnum.VOICE_TTS, fileName, new ByteArrayInputStream(voice))
                .url(OSSUrlGetRequestParams.builder()
                        .folder(OSSYunJiSpeechFolderEnum.VOICE_TTS)
                        .key(fileName)
                        .build());
        transTtsLogService.update(Wrappers.<TransTtsLog>lambdaUpdate().set(TransTtsLog::getResult, fileUrl).eq(TransTtsLog::getId, logId));

        TransOssFile ossFile = transOssFileService.getOssFile(prefix, suffix);
        if (ossFile == null) {
            TransOssFile transOssFile = new TransOssFile();
            transOssFile.setPrefix(prefix);
            transOssFile.setSuffix(suffix);
            transOssFile.setFileUrl(fileUrl);
            transOssFileService.save(transOssFile);
        }
        log.info("【「{}」】上传音频文件完成 -> 设备编号为：{}, 音频长度为：{}, 保存的日志id为：{}, oss访问地址为：{}", mode, deviceTag, voice.length, logId, fileUrl);
    }
}
