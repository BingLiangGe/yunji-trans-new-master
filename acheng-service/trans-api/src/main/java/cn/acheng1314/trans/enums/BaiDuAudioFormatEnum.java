package cn.acheng1314.trans.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.stream.Stream;

@AllArgsConstructor
public enum BaiDuAudioFormatEnum {

    //3为mp3格式(默认)； 4为pcm-16k；5为pcm-8k；6为wav（内容同pcm-16k）;
    MP3("pm3", 3),

    WAV("wav", 6),

    PCM("pcm", 4);

    private final String key;

    @Getter
    private final Integer value;

    public static BaiDuAudioFormatEnum getEnum(String key) {
        return Stream.of(BaiDuAudioFormatEnum.values())
                .filter(item -> item.key.equals(key))
                .findFirst().orElse(BaiDuAudioFormatEnum.PCM);
    }

}
