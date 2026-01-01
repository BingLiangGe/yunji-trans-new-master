package acheng1314.cn.enums;

import acheng1314.cn.exceptions.BusinessException;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.stream.Stream;

/**
 * @Title: TTS返回的音频流格式枚举
 * @Author: X-TAN
 * @Date: 2020/5/19 19:44
 */
@Getter
@AllArgsConstructor
public enum AudioFormatEnum {

    MP3("mp3"),

    WAV("wav"),

    PCM("pcm"),

    OPUS("opus"),

    OPUS_OGG("opus_ogg");

    private final String value;

    public static AudioFormatEnum getEnum(String value) {
        if ("ogg_opus".equalsIgnoreCase(value)) return AudioFormatEnum.OPUS_OGG;
        return Stream.of(AudioFormatEnum.values())
                .filter(item -> item.getValue().equalsIgnoreCase(value))
                .findFirst().orElseThrow(() -> new BusinessException("错误的格式！"));
    }
}
