package cn.acheng1314.xiaoniu.model;

import lombok.Data;

import java.io.Serializable;

/**
 * ASR请求实体
 */
@Data
public class AsrRequest implements Serializable {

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

    public AsrResponse initResponse() {
        AsrResponse response = new AsrResponse();
        response.setAction(this.action);
        response.setDc(Boolean.FALSE);
        response.setSeq(this.seq);
        return response;
    }

}
