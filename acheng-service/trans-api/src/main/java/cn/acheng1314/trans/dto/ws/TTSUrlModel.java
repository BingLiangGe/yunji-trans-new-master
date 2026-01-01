package cn.acheng1314.trans.dto.ws;

import lombok.Data;


@Data
public class TTSUrlModel{

    private String flag;

    private String data;

    private Integer fromId;

    private Boolean isCompress;

    private String gender;

    private String step;

    private String audioFormat;

    private Integer audioRate;

    private Boolean encrypt = Boolean.FALSE;
}
