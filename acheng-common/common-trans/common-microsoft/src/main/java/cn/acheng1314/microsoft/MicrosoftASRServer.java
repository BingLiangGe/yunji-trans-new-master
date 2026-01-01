package cn.acheng1314.microsoft;

import acheng1314.cn.enums.AudioFormatEnum;
import cn.acheng1314.microsoft.utils.WavStream;
import com.microsoft.cognitiveservices.speech.*;
import com.microsoft.cognitiveservices.speech.audio.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import java.io.InputStream;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicReference;

/**
 * 微软翻译工具类
 */
@Slf4j
@Component
@Scope(value = "prototype")
public class MicrosoftASRServer {
    /**
     * 音频翻译成文本
     *
     * @param region                地区
     * @param speechSubscriptionKey 秘钥
     * @param sourcesLanguageCode   语言code
     * @param inputStream           音频文件
     * @return
     */
    public String voiceToText(String region, String speechSubscriptionKey, String sourcesLanguageCode, InputStream inputStream, AudioFormatEnum audioFormat) {
        AtomicReference<String> result = new AtomicReference<>();

        // 创建具有指定语音配置的实例
        // 配置密钥，指定区域
        SpeechConfig config = SpeechConfig.fromSubscription(speechSubscriptionKey, region);
        config.setSpeechRecognitionLanguage(sourcesLanguageCode);

        // 从输入流中获取音频内容
        PullAudioInputStreamCallback callback = new WavStream(inputStream);

        //是否使用压缩音频使用压缩音频
        AudioConfig audioConfig = AudioFormatEnum.OPUS_OGG.equals(audioFormat)
                ? AudioConfig.fromStreamInput(AudioInputStream.createPullStream(callback, AudioStreamFormat.getCompressedFormat(AudioStreamContainerFormat.OGG_OPUS)))
                : AudioConfig.fromStreamInput(callback);

        // 使用音频流输入创建语音识别器
        SpeechRecognizer recognizer = new SpeechRecognizer(config, audioConfig);
        try {
            //同步模式开启
            Future<SpeechRecognitionResult> task = recognizer.recognizeOnceAsync();

            //获取同步结果
            SpeechRecognitionResult futureResult = task.get();

            switch (futureResult.getReason()) {
                case RecognizedSpeech: {
                    result.set(futureResult.getText());
                }
                break;
                case NoMatch:
                    log.info("微软翻译服务 -> 翻译错误，没有匹配的结果，请检查语言是否支持！");
                    break;
                case Canceled: {
                    CancellationDetails cancellation = CancellationDetails.fromResult(futureResult);
                    log.info("微软翻译 -> Reason={}", cancellation.getReason());
                    if (cancellation.getReason() == CancellationReason.Error) {
                        log.info("微软翻译服务 -> 翻译错误，" + cancellation.getErrorCode());
                        log.info("微软翻译服务 -> 翻译错误，" + cancellation.getErrorDetails());
                        log.info("微软翻译服务 -> 翻译错误，是否更新了subscription相关信息?");
                        log.info("微软翻译服务 -> 翻译错误，请检查微软翻译相关配置信息！");
                    }
                }
                break;
                default: {
                }
                break;
            }
            futureResult.close();
            return result.get();
        } catch (Exception e) {
            log.info("微软--->ASR 异常", e);
            return null;
        } finally {
            callback.close();
            config.close();
            recognizer.stopKeywordRecognitionAsync();
            recognizer.stopContinuousRecognitionAsync();
            //recognizer.close();
        }
    }
}
