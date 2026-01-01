package cn.acheng1314.trans.dto.ws;

import cn.acheng1314.trans.enums.TranslationModeEnum;
import lombok.Data;

@Data
public class ASRModel {

    //start doing end
    private String flag;

    private String data;

    private Integer fromId;

    private String step = TranslationModeEnum.ASR.name();

    private String audioFormat;

    private Boolean encrypt = Boolean.FALSE;
}
