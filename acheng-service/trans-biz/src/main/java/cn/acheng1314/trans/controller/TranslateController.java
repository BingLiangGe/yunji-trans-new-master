package cn.acheng1314.trans.controller;

import acheng1314.cn.constants.AliYunConstants;
import acheng1314.cn.enums.AudioFormatEnum;
import acheng1314.cn.enums.AudioRateEnum;
import acheng1314.cn.model.ResponseWrap;
import acheng1314.cn.util.AudioConvertUtil;
import acheng1314.cn.util.Byte2StringUtil;
import acheng1314.cn.util.Pcm2Wav;
import cn.acheng1314.aliyun.OSSClient;
import cn.acheng1314.aliyun.enums.OSSBucketEnum;
import cn.acheng1314.aliyun.enums.OSSYunJiSpeechFolderEnum;
import cn.acheng1314.aliyun.model.OSSUrlGetRequestParams;
import cn.acheng1314.baidu.utils.MD5;
import cn.acheng1314.device.dto.GetDeviceByTagDTO;
import cn.acheng1314.device.entity.Device;
import cn.acheng1314.device.feign.RemoteDeviceApi;
import cn.acheng1314.pay.utils.StringUtils;
import cn.acheng1314.trans.cache.OssEndpointUrlCache;
import cn.acheng1314.trans.config.WordUtil;
import cn.acheng1314.trans.dto.AsrReqDTO;
import cn.acheng1314.trans.dto.TtReqDTO;
import cn.acheng1314.trans.dto.TtsReqDTO;
import cn.acheng1314.trans.entity.TransOssFile;
import cn.acheng1314.trans.entity.TransTtLog;
import cn.acheng1314.trans.enums.TranslationModeEnum;
import cn.acheng1314.trans.enums.TranslatorNameEnum;
import cn.acheng1314.trans.service.ITransDocumentService;
import cn.acheng1314.trans.service.ITransLangTtsDefaultService;
import cn.acheng1314.trans.service.ITransOssFileService;
import cn.acheng1314.trans.translation.Translator;
import cn.acheng1314.trans.translation.TranslatorElection;
import cn.acheng1314.trans.translation.common.enums.TTSGenderEnum;
import cn.acheng1314.trans.translation.common.model.ChannelResponseModel;
import cn.acheng1314.trans.translation.common.model.basics.TranslateRequestModel;
import cn.acheng1314.trans.vo.AllSupportLangVO;
import cn.acheng1314.trans.vo.LangSupportVO;
import cn.acheng1314.trans.websoket.v2.component.BaseComponentV2;
import com.alibaba.fastjson.JSONObject;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.MediaType;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/trans")
@Api(tags = "翻译相关接口")
@Slf4j
public class TranslateController {

    @Autowired
    private Translator translator;

    @Autowired
    private ITransLangTtsDefaultService transLangTtsDefaultService;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Autowired
    private TranslatorElection translatorElection;

    @Autowired
    private ITransDocumentService transDocumentService;

    @Autowired
    private OssEndpointUrlCache ossEndpointUrlCache;

    @Autowired
    private ITransOssFileService transOssFileService;

    @Autowired
    private RemoteDeviceApi remoteDeviceApi;

    @Autowired
    private WordUtil wordUtil;

    @Autowired
    private BaseComponentV2 baseComponentV2;

    @ApiOperation(value = "文本翻译", httpMethod = "POST")
    @PostMapping(value = "/textTrans", produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ResponseWrap<String> translate(@Validated @RequestBody TtReqDTO dto) {

        ChannelResponseModel response = translator.translate(TranslateRequestModel.builder()
                .deviceTag(dto.getDeviceId())
                .data(dto.getText())
                .translationMode(TranslationModeEnum.TT)
                .sourcesLanguageId(dto.getFromId().intValue())
                .targetLanguageId(dto.getToId().intValue())
                .requestId(UUID.randomUUID().toString().replaceAll("-", ""))
                .build());

        if (Boolean.TRUE.equals(response.getSuccess())) {
            return ResponseWrap.<String>instance().ok(response.getText(), "成功");
        }
        return ResponseWrap.<String>instance().notFound("翻译失败");
    }

    @ApiOperation(value = "语音合成", httpMethod = "POST")
    @PostMapping(value = "/getTTS", produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ResponseWrap<String> tts(@Validated @RequestBody TtsReqDTO dto) {

        ChannelResponseModel response = translator.translate(TranslateRequestModel.builder()
                .deviceTag(dto.getDeviceId())
                .data(dto.getText())
                .ttsGender(TTSGenderEnum.WOMAN)
                .translationMode(TranslationModeEnum.TTS)
                .sourcesLanguageId(dto.getLangId().intValue())
                .requestId(UUID.randomUUID().toString().replaceAll("-", ""))
                .build());

        if (Boolean.TRUE.equals(response.getSuccess())) {
            return ResponseWrap.<String>instance().ok(Byte2StringUtil.byteArrayToHexString(response.getVoice()), "成功");
        }

        return ResponseWrap.<String>instance().notFound("合成失败");
    }

    @ApiOperation(value = "语音合成", httpMethod = "POST")
    @PostMapping(value = "/getTTSUrl", produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ResponseWrap<String> ttsUrl(@Validated @RequestBody TtsReqDTO dto) {

        Device device = remoteDeviceApi.getDeviceByTag(GetDeviceByTagDTO.builder().deviceTag(dto.getDeviceId()).build()).getData();

        String ossUrl = ossEndpointUrlCache.getOssUrl(device.getRegionId().toString());

        String prefix = String.format("%d-%s", dto.getLangId(), MD5.MD5Encode(dto.getText()));

        TransOssFile ossFile = transOssFileService.getOssFile(prefix);

        if (ossFile != null) {
            return ResponseWrap.<String>instance().ok(ossFile.getFileUrl(), "成功");
        }

        ChannelResponseModel response = translator.translate(TranslateRequestModel.builder()
                .deviceTag(dto.getDeviceId())
                .data(dto.getText())
                .ttsGender(TTSGenderEnum.WOMAN)
                .translationMode(TranslationModeEnum.TTS)
                .sourcesLanguageId(dto.getLangId().intValue())
                .requestId(UUID.randomUUID().toString().replaceAll("-", ""))
                .audioFormat(AudioFormatEnum.OPUS_OGG)
                .build());

        if (Boolean.TRUE.equals(response.getSuccess())) {
            OSSClient ossClient = OSSClient.Builder().accessKeyId(AliYunConstants.accessKeyId)
                    .accessKeySecret(AliYunConstants.secretAccessKey)
                    .endpoint(ossUrl)
                    .bucket(OSSBucketEnum.YJ_SPEECH_HK)
                    .build();

            String suffix = AudioFormatEnum.OPUS_OGG.equals(response.getAudioFormatEnum()) ? "ogg" : response.getAudioFormatEnum().getValue();

            String fileName = prefix.concat(".").concat(suffix);
            String fileUrl = ossClient.put(OSSYunJiSpeechFolderEnum.VOICE_TTS, fileName, new ByteArrayInputStream(response.getVoice()))
                    .url(OSSUrlGetRequestParams.builder()
                            .folder(OSSYunJiSpeechFolderEnum.VOICE_TTS)
                            .key(fileName)
                            .build());

            TransOssFile transOssFile = new TransOssFile();
            transOssFile.setPrefix(prefix);
            transOssFile.setSuffix(suffix);
            transOssFile.setFileUrl(fileUrl);
            transOssFileService.save(transOssFile);

            return ResponseWrap.<String>instance().ok(fileUrl, "成功");
        }

        return ResponseWrap.<String>instance().notFound("合成失败");
    }

    @ApiOperation(value = "语音识别-不编码", httpMethod = "POST")
    @PostMapping(value = "/speechToText", produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ResponseWrap<String> asr(@Validated @RequestBody AsrReqDTO dto) {

        byte[] data = Byte2StringUtil.hexStringToByteArray(dto.getData());

        TranslatorNameEnum translatorNameEnum = initTranslator(dto.getLangId().intValue(), dto.getDeviceId(), Boolean.FALSE);

        if (StringUtils.isBlank(dto.getAudioFormat())) {
            dto.setAudioFormat("pcm");
        }

        switch (AudioFormatEnum.getEnum(dto.getAudioFormat())) {
            case OPUS_OGG: {
                if (!TranslatorNameEnum.GOOGLE.equals(translatorNameEnum) && !TranslatorNameEnum.MICROSOFT.equals(translatorNameEnum)) {
                    long startTime = System.currentTimeMillis();
                    data = AudioConvertUtil.INSTANCE.formatConvert(data, AudioFormatEnum.OPUS_OGG, AudioFormatEnum.PCM, AudioRateEnum.RATE_16000);
                    log.info("【「ASR」<->「END」】OGG音频转换为PCM耗时 -> {}ms", System.currentTimeMillis() - startTime);
                    dto.setAudioFormat(AudioFormatEnum.PCM.getValue());
                }
                break;
            }
            case WAV: {
                data = Pcm2Wav.wavToPcm(data);
                dto.setAudioFormat(AudioFormatEnum.PCM.getValue());
                break;
            }
            default: {
                dto.setAudioFormat(AudioFormatEnum.PCM.getValue());
                break;
            }
        }

        ChannelResponseModel response = translator.translate(TranslateRequestModel.builder()
                .translator(TranslatorNameEnum.GOOGLE)
                .deviceTag(dto.getDeviceId())
                .data(data)
                .translationMode(TranslationModeEnum.ASR)
                .sourcesLanguageId(dto.getLangId().intValue())
                .requestId(UUID.randomUUID().toString().replaceAll("-", ""))
                .audioFormat(AudioFormatEnum.getEnum(dto.getAudioFormat()))
                .build());
        log.info("ASR HTTP翻译返回结果->{}", JSONObject.toJSONString(response));

        if (Boolean.TRUE.equals(response.getSuccess())) {
            return ResponseWrap.<String>instance().ok(response.getText(), "成功");
        }

        return ResponseWrap.<String>instance().notFound("识音失败");
    }

    @PostMapping(value = "/post/speechToText")
    public ResponseWrap<String> postAsr(@Validated AsrReqDTO dto, @RequestParam MultipartFile file) throws IOException {

        byte[] data = file.getBytes();

        TranslatorNameEnum translatorNameEnum = initTranslator(dto.getLangId().intValue(), dto.getDeviceId(), Boolean.FALSE);

        if (StringUtils.isBlank(dto.getAudioFormat())) {
            dto.setAudioFormat("pcm");
        }

        switch (AudioFormatEnum.getEnum(dto.getAudioFormat())) {
            case OPUS_OGG: {
                if (!TranslatorNameEnum.GOOGLE.equals(translatorNameEnum) && !TranslatorNameEnum.MICROSOFT.equals(translatorNameEnum)) {
                    long startTime = System.currentTimeMillis();
                    data = AudioConvertUtil.INSTANCE.formatConvert(data, AudioFormatEnum.OPUS_OGG, AudioFormatEnum.PCM, AudioRateEnum.RATE_16000);
                    log.info("【「ASR」<->「END」】OGG音频转换为PCM耗时 -> {}ms", System.currentTimeMillis() - startTime);
                    dto.setAudioFormat(AudioFormatEnum.PCM.getValue());
                }
                break;
            }
            case WAV: {
                data = Pcm2Wav.wavToPcm(data);
                dto.setAudioFormat(AudioFormatEnum.PCM.getValue());
                break;
            }
            default: {
                dto.setAudioFormat(AudioFormatEnum.PCM.getValue());
                break;
            }
        }

        ChannelResponseModel response = translator.translate(TranslateRequestModel.builder()
                .deviceTag(dto.getDeviceId())
                .data(data)
                .translationMode(TranslationModeEnum.ASR)
                .sourcesLanguageId(dto.getLangId().intValue())
                .requestId(UUID.randomUUID().toString().replaceAll("-", ""))
                .audioFormat(AudioFormatEnum.getEnum(dto.getAudioFormat()))
                .build());
        log.info("ASR HTTP翻译返回结果->{}", JSONObject.toJSONString(response));

        if (Boolean.TRUE.equals(response.getSuccess())) {
            return ResponseWrap.<String>instance().ok(response.getText(), "成功");
        }

        return ResponseWrap.<String>instance().notFound("识音失败");
    }

    @GetMapping("/redisW")
    public ResponseWrap redisW() {
        String key = "trans:test";
        TransTtLog log = new TransTtLog();
        log.setId(UUID.randomUUID().toString());
        log.setChannelId(99L);
        log.setRegion("qweqwe");
        log.setToId(99L);
        log.setFromId(99L);
        log.setCreateTime(LocalDateTime.now());
        log.setUpdateTime(LocalDateTime.now());
        redisTemplate.opsForValue().set(key, log);
        return ResponseWrap.instance().wrap("000", "ok");
    }

    @GetMapping("/redisR")
    public ResponseWrap redisR() {
        String key = "trans:test";
        Object o = redisTemplate.opsForValue().get(key);
        return ResponseWrap.instance().wrap(o, "ok");
    }

    /**
     * 获取渠道支持语种列表
     *
     * @return
     */
    @GetMapping("/getLangSupport")
    public ResponseWrap<LangSupportVO> getLangSupport() {
        return transLangTtsDefaultService.getLangSupport();
    }

    /**
     * 获取网优所支持的语言
     * @return
     */
    @GetMapping("/getWangYouSupport")
    public ResponseWrap<List<AllSupportLangVO>> getWangYouSupport(){
        return ResponseWrap.<AllSupportLangVO>instance().list(transLangTtsDefaultService.getWangYouSupport());
    }


    @PostMapping("/doc")
    public ResponseWrap<String> transDoc(MultipartFile file) throws IOException {
        byte[] wordBytes = wordUtil.wordTranslate(file.getInputStream(), text -> {
            ChannelResponseModel translate = baseComponentV2.translate(
                    baseComponentV2.getTranslatorRequest("", "30", System.currentTimeMillis() + "", 122, 13, null)
                            .toBuilder()
                            .translationMode(TranslationModeEnum.TT)
                            .data(text)
                            .build()
            );
            return translate.getText();
        });
        OSSClient builder = OSSClient.Builder(OSSBucketEnum.YJ_SPEECH_HK, "http://oss-accelerate.aliyuncs.com");
        String url = builder.put(OSSYunJiSpeechFolderEnum.TT_FILE, "textFile.doc", new ByteArrayInputStream(wordBytes))
                .url(OSSUrlGetRequestParams.builder()
                        .folder(OSSYunJiSpeechFolderEnum.TT_FILE)
                        .key("textFile.doc")
                        .build());
        return ResponseWrap.<String>instance().ok(url);
    }


//    @PostMapping("getWangYouToken")
//    public String getWangYouToken(@RequestBody WYMobileAuthDevice authDevice) throws SignatureException {
//        String appId = "xo7yc6x";
//        String tokenHost = "http://47.244.168.160:8802/requestToken";
//        authDevice.setImei(ImeiEnum.values()[0].getValue());
//        return WYMobileUtil.requestToken(authDevice, appId, tokenHost);
//    }

    /**
     * 在音频传输的过程中去获取翻译服务源
     */
    private TranslatorNameEnum initTranslator(Integer fromId, String deviceTag, Boolean hasToken) {
        TranslatorNameEnum election = translatorElection.election(deviceTag, TranslationModeEnum.ASR, fromId, fromId, null, hasToken);
        return election;
    }
}
