package cn.acheng1314.trans.controller;

import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.trans.enums.TranslationModeEnum;
import cn.acheng1314.trans.enums.TranslatorNameEnum;
import cn.acheng1314.trans.translation.Translator;
import cn.acheng1314.trans.translation.common.enums.TTSGenderEnum;
import cn.acheng1314.trans.translation.common.model.ChannelResponseModel;
import cn.acheng1314.trans.translation.common.model.basics.TranslateRequestModel;
import cn.acheng1314.vad.VadUtil;
import cn.acheng1314.vad.model.SlicesModel;
import com.alibaba.fastjson.JSONObject;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;

/**
 * @Title: HTTP翻译接口
 * @Author: X-TAN
 * @Date: 2020/5/14 20:25
 */

@Slf4j
@RestController
@RequestMapping("translate")
public class TranslateControllerV2 {

    @Autowired
    private Translator translator;

    /**
     * 语音转文本
     *
     * @param jsonObject
     * @return
     */
    @PostMapping("asr")
    public ResponseWrap<String> voiceToText(@RequestBody JSONObject jsonObject) {

        // 需要翻译的文本内容
        String voice = jsonObject.getString("voice");

        //源语种id
        Integer sourceLanguageId = jsonObject.getInteger("sourceLanguageId");

        String deviceTag = jsonObject.getString("deviceTag");

        //翻译
        ChannelResponseModel response = translator.translate(TranslateRequestModel.builder()
                .deviceTag(deviceTag)
                .translationMode(TranslationModeEnum.ASR)
                .sourcesLanguageId(sourceLanguageId)
                .data(Base64.getDecoder().decode(voice))
                .build());

        //如果返回失败，返回错误信息
        if (Boolean.FALSE.equals(response.getSuccess())) {
            return ResponseWrap.<String>instance().initHttpCode(HttpStatus.BAD_REQUEST, response.getMsg());
        }
        //返回翻译结果
        return ResponseWrap.<String>instance().ok(response.getText(), response.getMsg());
    }

    /**
     * 文本翻译
     *
     * @param jsonObject
     * @return
     */
    @PostMapping("tt")
    public ResponseWrap<String> textToText(@RequestBody JSONObject jsonObject) {
        // 需要翻译的文本内容
        String text = jsonObject.getString("text");
        //源语种id
        Integer sourceLanguageId = jsonObject.getInteger("sourceLanguageId");
        //目标语种id
        Integer targetLanguageId = jsonObject.getInteger("targetLanguageId");

        String deviceTag = jsonObject.getString("deviceTag");

        //翻译
        ChannelResponseModel response = translator.translate(TranslateRequestModel.builder()
                .deviceTag(deviceTag)
                .translationMode(TranslationModeEnum.TT)
                .targetLanguageId(targetLanguageId)
                .sourcesLanguageId(sourceLanguageId)
                .data(text)
                .build());

        //如果返回失败，返回错误信息
        if (Boolean.FALSE.equals(response.getSuccess())) {
            return ResponseWrap.<String>instance().initHttpCode(HttpStatus.BAD_REQUEST, response.getMsg());
        }
        //返回翻译结果
        return ResponseWrap.<String>instance().ok(response.getText(), response.getMsg());
    }

    /**
     * 文本转语音
     *
     * @param jsonObject
     * @return
     */
    @PostMapping("tts")
    public ResponseWrap<String> textToVoice(@RequestBody JSONObject jsonObject) {

        // 需要翻译的文本内容
        String text = jsonObject.getString("text");

        //源语种id
        Integer sourceLanguageId = jsonObject.getInteger("sourceLanguageId");

        String deviceTag = jsonObject.getString("deviceTag");

        //翻译
        ChannelResponseModel response = translator.translate(TranslateRequestModel.builder()
                .deviceTag(deviceTag)
                .translationMode(TranslationModeEnum.TTS)
                .ttsGender(TTSGenderEnum.WOMAN)
                .sourcesLanguageId(sourceLanguageId)
                .data(text)
                .build());

        log.info("返回结果：{}", response.logData());

        //如果返回失败，返回错误信息
        if (Boolean.FALSE.equals(response.getSuccess())) {
            return ResponseWrap.<String>instance().initHttpCode(HttpStatus.BAD_REQUEST, response.getMsg());
        }
        //返回翻译结果
        return ResponseWrap.<String>instance().ok(Base64.getEncoder().encodeToString(ttsResultToRATE16000(response.getVoice(), response.getTranslatorName())), response.getMsg());
    }

    @SneakyThrows
    @PostMapping("vad")
    public ResponseWrap<List<SlicesModel>> vadTest(@RequestParam("file") MultipartFile file) {
        List<SlicesModel> slicesModels = VadUtil.vadAndSlicesResolve(file.getBytes());
        slicesModels.forEach(item -> item.setBytes(null));
        return ResponseWrap.<SlicesModel>instance().list(slicesModels);
    }

    @SneakyThrows
    @PostMapping("vadcallback")
    public ResponseWrap<List<SlicesModel>> vadcallback(@RequestParam("file") MultipartFile file) {
        List<SlicesModel> slicesModels = new ArrayList<>();
        VadUtil.vadAndSlicesResolve(file.getBytes(), model -> {
            model.setBytes(null);
            slicesModels.add(model);
        });
        return ResponseWrap.<SlicesModel>instance().list(slicesModels);
    }

    /**
     * tts返回16000采样率的音频
     *
     * @param data
     * @param translatorName
     * @return
     */
    private byte[] ttsResultToRATE16000(byte[] data, TranslatorNameEnum translatorName) {
        if (translatorName.equals(TranslatorNameEnum.ALEFEN)) {
            return data;
        }
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        try {
            AudioInputStream audioIn = AudioSystem.getAudioInputStream(new ByteArrayInputStream(data));
            AudioFormat srcFormat = audioIn.getFormat();
            int targetSampleRate = 16000;

            AudioFormat dstFormat = new AudioFormat(srcFormat.getEncoding(),
                    targetSampleRate,
                    srcFormat.getSampleSizeInBits(),
                    srcFormat.getChannels(),
                    srcFormat.getFrameSize(),
                    srcFormat.getFrameRate(),
                    srcFormat.isBigEndian());

            AudioInputStream convertedIn = AudioSystem.getAudioInputStream(dstFormat, audioIn);

            byte[] buff = new byte[targetSampleRate / 2];

            while (convertedIn.read(buff) != -1) {
                outputStream.write(buff);
            }
            convertedIn.close();
            audioIn.close();
            return outputStream.toByteArray();
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            try {
                outputStream.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        return null;
    }
}
