package cn.acheng1314.trans.dto.ws.v5;

import acheng1314.cn.enums.AudioFormatEnum;
import cn.acheng1314.trans.enums.TtsReturnDataTypeEnum;
import com.alibaba.fastjson.JSON;
import lombok.Data;

import java.io.Serializable;

/**
 * ASR请求与响应传输实体
 */
@Data
public class ATSControlDTO extends BaseControlDTO implements Serializable {

    /**
     * 标记，在上送asr会有START/DOING/END类型
     */
    private String flag;

    /**
     * asr音频流格式 例如（pcm, ogg_opus）
     */
    private String asrFormat;

    /**
     * 源语言id
     */
    private Integer from;

    /**
     * 消息步骤
     */
    private String step;

    /**
     * 目标语言id
     */
    private Integer to;

    /**
     * tts音频流格式 例如（wav, mp3, ogg_opus）
     */
    private String ttsFormat;

    /**
     * 是否需要动态修正
     */
    private Boolean dc;

    /**
     * tts返回的是音频流还是音频地址
     */
    private String returnDataType = TtsReturnDataTypeEnum.URL.name();

    /**
     * 是否为ASR最终结果
     */
    private Boolean isLast;

    public String toJSONString() {
        super.setAction(super.getAction().toUpperCase());
        return JSON.toJSONString(this);
    }
}