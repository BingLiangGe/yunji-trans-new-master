package cn.acheng1314.vad.model;

import acheng1314.cn.enums.AudioFormatEnum;
import lombok.*;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SlicesModel {

    /**
     * 音频的格式
     */
    private  AudioFormatEnum audioFormat;

    /**
     * 音频文件的文件流
     */
    private  byte[] bytes;

    /**
     * 音频时长（s）
     */
    private  double duration;

    /**
     * 切片音频在所有音频中的开始时间（s）
     */
    private  double startInAllAudioTime;

    /**
     * 切片音频在所有音频中的开始时间（s）
     */
    private  double endInAllAudioTime;

    public static SlicesModel Builder(AudioFormatEnum format, byte[] bytes, double duration, double startInAllAudioTime, double endInAllAudioTime) {
        return SlicesModel.builder()
                .audioFormat(format)
                .bytes(bytes)
                .duration(duration)
                .startInAllAudioTime(startInAllAudioTime)
                .endInAllAudioTime(endInAllAudioTime)
                .build();
    }
}

