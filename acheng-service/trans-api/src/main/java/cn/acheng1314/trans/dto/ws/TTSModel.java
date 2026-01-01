package cn.acheng1314.trans.dto.ws;

import cn.acheng1314.trans.enums.TranslationModeEnum;
import lombok.Data;

@Data
public class TTSModel {

    private String flag;

    private String data;

    private Integer fromId;

    private String step = TranslationModeEnum.TTS.name();

    private Boolean isCompress;

    private String gender;

    private String audioFormat;

    private Integer audioRate;


    private Boolean encrypt = Boolean.FALSE;

    public static TTSModel builder(Integer fromId, String data) {
        return builder(fromId, data, null);
    }

    public static TTSModel builder(Integer fromId, String data, String audioFormat) {
        TTSModel tts = new TTSModel();
        tts.setFromId(fromId);
        tts.setData(data);
        tts.setAudioFormat(audioFormat);
        return tts;
    }

}
