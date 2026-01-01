package cn.acheng1314.google;


import acheng1314.cn.enums.AudioFormatEnum;
import acheng1314.cn.exceptions.BusinessException;
import acheng1314.cn.util.Pcm2Wav;
import acheng1314.cn.util.okhttp.HttpMethod;
import acheng1314.cn.util.okhttp.OkUtil;
import acheng1314.cn.util.okhttp.utils.FileUtil;
import cn.acheng1314.google.enums.GoogleEnum;
import cn.acheng1314.google.model.GoogleTTRequest;
import com.google.api.gax.rpc.ClientContext;
import com.google.api.gax.rpc.UnaryCallSettings;
import com.google.cloud.speech.v1.*;
import com.google.cloud.speech.v1.stub.GrpcSpeechStub;
import com.google.cloud.speech.v1.stub.SpeechStub;
import com.google.cloud.speech.v1.stub.SpeechStubSettings;
import com.google.cloud.texttospeech.v1.*;
import com.google.protobuf.ByteString;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.threeten.bp.Duration;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.List;

/**
 * 谷歌工具类
 */
@Slf4j
public class GoogleServer {


    /**
     * 文本翻译成文本
     *
     * @param request
     * @return
     */
    public static String textToText(GoogleTTRequest request) {
        String url = String.format("%s%s", request.getHost(), GoogleEnum.translate.getType());
        return OkUtil.instance(url)
                .method(HttpMethod.POST)
                .params("q", request.getText())
                .params("target", request.getTargetLanguageCode())
                .params("key", request.getKey())
                .execute();
    }

    /**
     * 文本翻译成语音
     *
     * @param text         文本内容
     * @param languageCode 语言code
     * @param gender       音频发声种类
     * @return
     */
    public static byte[] textToVoice(String text, String languageCode, SsmlVoiceGender gender, AudioFormatEnum audioFormatEnum) {
        // Instantiates a client
        try (TextToSpeechClient textToSpeechClient = TextToSpeechClient.create()) {
            // Set the text input to be synthesized
            SynthesisInput input = SynthesisInput.newBuilder()
                    .setText(text)
                    .build();
            // Build the voice request, select the language code ("en-US") and the ssml voice gender
            // ("neutral")
            VoiceSelectionParams voice = VoiceSelectionParams.newBuilder()
                    .setLanguageCode(languageCode)
                    .setSsmlGender(gender)
                    .build();

            // Select the type of audio file you want returned
            AudioConfig audioConfig = AudioConfig.newBuilder()
                    .setAudioEncoding(ttsAudioEncoding(audioFormatEnum))
                    .build();
            // Perform the text-to-speech request on the text input with the selected voice parameters and
            // audio file type
            SynthesizeSpeechResponse response = textToSpeechClient.synthesizeSpeech(input, voice,
                    audioConfig);
            // Get the audio contents from the response
            ByteString audioContents = response.getAudioContent();

            return audioContents.toByteArray();
        } catch (IOException e) {
            log.info("Google TTS 异常--->");
            log.info(e.getMessage());
            return null;
        }
    }

    /**
     * 语音翻译成文本
     *
     * @param langCode
     * @param voice
     * @return
     */
    public static String voiceToText(String langCode, byte[] voice, AudioFormatEnum audioFormat) {
        SpeechSettings.Builder speechSettingsBuilder =
                SpeechSettings.newBuilder();
        speechSettingsBuilder
                .recognizeSettings()
                .setRetrySettings(
                        speechSettingsBuilder.recognizeSettings().getRetrySettings().toBuilder()
                                .setTotalTimeout(Duration.ofSeconds(120))
                                .build());

        try (SpeechClient speechClient = SpeechClient.create(speechSettingsBuilder.build())) {
            ByteString audioBytes = ByteString.copyFrom(voice);
            // Builds the sync recognize request
            RecognitionConfig config = RecognitionConfig.newBuilder()
                    .setEncoding(asrAudioEncoding(audioFormat))
                    .setSampleRateHertz(16000)
                    .setLanguageCode(langCode)
                    //添加标点符号
                    .setEnableAutomaticPunctuation(Boolean.TRUE)
                    .build();
            RecognitionAudio audio = RecognitionAudio.newBuilder()
                    .setContent(audioBytes)
                    .build();

            RecognizeResponse response = speechClient.recognize(config, audio);
            List<SpeechRecognitionResult> results = response.getResultsList();

            StringBuilder sb = new StringBuilder();
            for (SpeechRecognitionResult result : results) {
                SpeechRecognitionAlternative alternative = result.getAlternativesList().get(0);
                sb.append(alternative.getTranscript());
            }
            return sb.toString();
        } catch (IOException e) {
            log.info("google翻译 -> 异常：", e);
            return null;
        }
    }

    private static RecognitionConfig.AudioEncoding asrAudioEncoding(AudioFormatEnum audioFormat) {
        if (audioFormat == null) {
            return RecognitionConfig.AudioEncoding.LINEAR16;
        }
        switch (audioFormat) {
            case OPUS_OGG:
                return RecognitionConfig.AudioEncoding.OGG_OPUS;
            case PCM:
            case WAV:
                return RecognitionConfig.AudioEncoding.LINEAR16;
            default:
                throw new BusinessException("[谷歌ASR] -> 暂不支持文件类型：" + audioFormat);
        }
    }

    private static AudioEncoding ttsAudioEncoding(AudioFormatEnum audioFormat) {
        switch (audioFormat) {
            case OPUS_OGG:
                return AudioEncoding.OGG_OPUS;
            case MP3:
                return AudioEncoding.MP3;
            default:
                return AudioEncoding.LINEAR16;
        }
    }

    @SneakyThrows
    public static void main(String[] args) throws FileNotFoundException {
//        byte[] bytes = FileUtil.file2byte("/Users/cheng/Downloads/record2.opus");
//        voiceToTextEncode("zh", bytes);

//        FileUtil.bytes2File(Pcm2Wav.parse(
//                textToVoice("現在、次の2つの問題が見つかりました。1TTS音声の再生速度が速すぎる、テキストの2つの部分の翻訳が失敗する、3つのテキストの翻訳は中国語と英語の間の他の言語にしか変換できない。 、0から5の範囲では、デフォルトの発話速度であり、最も遅い発話速度でもありますが、すべてが通常の発話速度を大幅に上回っています。検査後、それは通常、通常の発話速度の2倍以上です。たとえば、映画を視聴しました通常の再生速度は、TTSの発音速度よりも2倍速く、わずかに遅くなります。",
//                        "jp", SsmlVoiceGender.FEMALE),
//                24000), "/Users/cheng/google-tts-jp.wav");
//        byte[] bytes=FileUtil.file2byte("D:/test/file3.opus");
//        String str=voiceToText("zh",bytes,AudioFormatEnum.OPUS_OGG);
//        System.out.println(str);
    }
}
