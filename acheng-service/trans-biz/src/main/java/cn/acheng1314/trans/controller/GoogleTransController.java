package cn.acheng1314.trans.controller;

import acheng1314.cn.enums.AudioFormatEnum;
import cn.acheng1314.google.GoogleServer;
import cn.acheng1314.trans.translation.common.model.asr.GoogleChannelRequestModel;
import cn.acheng1314.trans.translation.common.model.basics.TranslateChannelRequestModel;
import com.google.cloud.texttospeech.v1.SsmlVoiceGender;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@Slf4j
@RestController
@RequestMapping("google")
public class GoogleTransController {


   /* @PostMapping("asr")
    public void asr(MultipartFile file, String code, String audio) throws IOException {
        log.info("测试谷歌翻译开始{}", file.getName());
        String s = GoogleServer.voiceToText(code, file.getBytes(), AudioFormatEnum.getEnum(audio));
        log.info("谷歌翻译结果:{}", s);
        log.info("测试谷歌翻译结束{}", file.getName());
    }*/

    @PostMapping("/tts")
    public byte[] tts(@RequestBody TranslateChannelRequestModel requestModel){
        log.info("接收到请求");
        return GoogleServer.textToVoice((String) requestModel.getData(),requestModel.getSourcesLanguageCode(), SsmlVoiceGender.FEMALE,AudioFormatEnum.OPUS_OGG);
    }

    @PostMapping("/asr")
    public String asr(@RequestBody GoogleChannelRequestModel requestModel){
        log.info("Google -> [ASR] -> 接收到远程调用请求");
        return GoogleServer.voiceToText(requestModel.getLangCode(),requestModel.getVoice(),AudioFormatEnum.OPUS_OGG);
    }
}
