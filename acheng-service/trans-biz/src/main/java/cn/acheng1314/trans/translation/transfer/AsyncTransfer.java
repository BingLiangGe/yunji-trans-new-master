package cn.acheng1314.trans.translation.transfer;

import acheng1314.cn.enums.AudioFormatEnum;
import acheng1314.cn.util.Pcm2Wav;
import acheng1314.cn.util.SnowFlake;
import acheng1314.cn.util.okhttp.utils.FileUtil;
import cn.acheng1314.trans.enums.TranslationModeEnum;
import cn.acheng1314.trans.enums.TranslatorNameEnum;
import cn.acheng1314.trans.translation.Translator;
import cn.acheng1314.trans.translation.common.model.ChannelResponseModel;
import cn.acheng1314.trans.translation.common.model.basics.TranslateRequestModel;
import cn.acheng1314.trans.vo.AsyncTransferItemVO;
import cn.acheng1314.vad.VadUtil;
import cn.acheng1314.vad.VoicePointCheck;
import com.alibaba.fastjson.JSON;
import com.github.houbb.heaven.util.lang.StringUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
public class AsyncTransfer {


    @Autowired
    private Translator translator;


    /**
     * 获取异步转写后的结果
     */
    public List<AsyncTransferItemVO> transfer(String deviceTag, Integer langId, byte[] bytes, TranslatorNameEnum translatorName, double time) throws Exception {
        List<AsyncTransferItemVO> items = new ArrayList<>();
        long interval = System.currentTimeMillis();

        //50s以内的音频直接调用asr
//        if (time < 50) {
//            asr(deviceTag, langId, bytes, translatorName, BigDecimal.valueOf(time), interval, items);
//        } else {
            /**
             * 静音检测切片音频
             */
//            VadUtil.vadAndSlicesResolve(bytes, model -> {
//                        log.info("分段大小：{}", model.getBytes().length);
//                        asr(deviceTag, langId, model.getBytes(), translatorName, BigDecimal.valueOf(model.getStartInAllAudioTime()), interval, items);
//                    });
            VoicePointCheck.instance()
                    .limitTime(800)
                    .execute(bytes, model -> {
                        log.info("分段大小：{}", model.getBytes().length);
                        asr(deviceTag, langId, model.getBytes(), translatorName, BigDecimal.valueOf(model.getStartInAllAudioTime()), interval, items);
                    });
//        }
        return items;
    }


    /**
     * 调用asr得到音频识别结果
     *
     * @param deviceTag           设备编号
     * @param langId              语言id
     * @param bytes               识别内容
     * @param translatorName      提供识别的翻译通道
     * @param startInAllAudioTime 音频开始时间
     * @param interval            创建时间
     * @param items               结果收集集合
     */
    private void asr(String deviceTag, Integer langId, byte[] bytes, TranslatorNameEnum translatorName, BigDecimal startInAllAudioTime, long interval, List<AsyncTransferItemVO> items) {
        ChannelResponseModel translate = translator.translate(TranslateRequestModel.builder()
                .translationMode(TranslationModeEnum.ASR)
                .sourcesLanguageId(langId)
                .targetLanguageId(langId)
                .translator(translatorName)
                .requestId(SnowFlake.nextId() + "")
                .data(Pcm2Wav.wavToPcm(bytes))
                .deviceTag(deviceTag)
                .audioFormat(AudioFormatEnum.PCM)
                .build());
        //识别成功 封装识别对象
        if (translate.getSuccess()) {
            if (StringUtil.isNotBlank(translate.getText())){
                items.add(AsyncTransferItemVO.builder()
                        .createTime(startInAllAudioTime.longValue())
                        .from(langId)
                        .interval(interval)
                        .toText(translate.getText())
                        .uuid(SnowFlake.nextId() + "")
                        .build());
            }
            log.info("ASR转写成功, 设备号为:{} 当前索引位置:{}, 翻译文本:{}", deviceTag, items.size(), translate.getText());
        } else {
            log.error("翻译失败，返回内容为：{}", JSON.toJSONString(translate));
        }
    }


    public static void main(String[] args) throws Exception {
        byte[] bytes = FileUtil.file2byte("/Users/apple/Desktop/test.pcm");


        VoicePointCheck.instance()
                .limitTime(800)
                .execute(bytes, model -> {
                    log.info("分段大小：{}", model.getBytes().length);
                    FileUtil.bytes2File(Pcm2Wav.parse(model.getBytes(), 16000), "/Users/apple/Desktop/" + System.currentTimeMillis() + ".wav");
                });

//                    VadUtil.vadAndSlicesResolve(bytes, model -> {
//                        log.info("分段大小：{}", model.getBytes().length);
////                        asr(deviceTag, langId, model.getBytes(), translatorName, BigDecimal.valueOf(model.getStartInAllAudioTime()), interval, items);
//                    });
    }
}
