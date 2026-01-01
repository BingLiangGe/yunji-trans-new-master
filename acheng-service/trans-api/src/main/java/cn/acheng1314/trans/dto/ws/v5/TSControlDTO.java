package cn.acheng1314.trans.dto.ws.v5;

import cn.acheng1314.trans.enums.TranslationModeEnum;
import cn.acheng1314.trans.enums.TtsReturnDataTypeEnum;
import com.alibaba.fastjson.JSON;
import lombok.Data;

import java.io.Serializable;

@Data
public class TSControlDTO extends BaseControlDTO implements Serializable {

    private String flag;

    private String data;

    private Integer from;

    private String step = TranslationModeEnum.TTS.name();

    private Boolean isCompress;

    private String gender;

    private String audioFormat;

    private Integer audioRate;

    private Integer to;
    /**
     * tts返回的是音频流还是音频地址
     */
    private String returnDataType = TtsReturnDataTypeEnum.URL.name();
    /**
     * 认证秘钥
     */
    private String token;

    private Boolean encrypt = Boolean.FALSE;


    public String toJSONString(){
        super.setAction(super.getAction().toUpperCase());
        return JSON.toJSONString(this);
    }

}
