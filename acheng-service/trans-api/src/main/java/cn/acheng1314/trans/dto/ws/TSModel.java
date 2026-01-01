package cn.acheng1314.trans.dto.ws;

import lombok.Data;

@Data
public class TSModel {

    //start doing end
    private String flag;

    private String data;

    private Integer fromId;

    private Integer toId;

    private String step;

    private String ttsAudioFormat;

    private String returnDataType;

}
