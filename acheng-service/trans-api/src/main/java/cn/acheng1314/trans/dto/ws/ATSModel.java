package cn.acheng1314.trans.dto.ws;

import cn.acheng1314.trans.enums.TranslationModeEnum;
import lombok.Data;

@Data
public class ATSModel {

    //start doing end
    private String flag;

    private String data;

    private Integer fromId;

    private Integer toId;

    private String step = TranslationModeEnum.ASR.name();

    private String ttsAudioFormat;

    private String asrAudioFormat;

    private String returnDataType;
}
