package cn.acheng1314.trans.ats.model;

import cn.acheng1314.trans.enums.TranslationModeEnum;
import lombok.Data;

import java.io.Serializable;

/**
 * ASR请求实体
 */
@Data
public class AtsRequest implements Serializable {

    /**
     * asr or ASR
     */
    private String action;

    /**
     * start doing end
     */
    private String flag;

    /**
     * 请求唯一标记 贯穿flag=start doing end
     */
    private String seq;

    /**
     * 音频流格式
     */
    private String format;

    /**
     * 识别语言id
     */
    private Integer from;

    /**
     * 翻译语言id
     */
    private Integer to;

    /**
     * 是否需要中间结果
     */
    private Boolean dc = Boolean.FALSE;

    public AtsResponse initResponse(AtsResponse response) {
        if (null != response) {
            response.setSeq(this.seq);
            response.setFrom(this.from);
            response.setTo(this.to);
            response.setStep(TranslationModeEnum.ASR.name());
            response.setIsLast(Boolean.FALSE);
            return response;
        }
        response = new AtsResponse();
        response.setAction(this.action.toUpperCase());
        response.setIsLast(Boolean.FALSE);
        response.setSeq(this.seq);
        response.setFrom(from);
        response.setTo(to);
        return response;
    }
}
