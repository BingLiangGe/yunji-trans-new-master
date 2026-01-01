package cn.acheng1314.trans.dto.ws.v5;

import com.alibaba.fastjson.JSON;
import lombok.Data;

import java.io.Serializable;

@Data
public class RASRControlDTO extends BaseControlDTO implements Serializable {

    /**
     * 标记，在上送asr会有START/DOING/END类型
     */
    private String flag;

    /**
     * asr音频流格式 例如（wav, pcm, ogg_opus）
     */
    private String format;
    /**
     * 源语言id
     */
    private Integer from;

    /**
     * 目标语言id
     */
    private Integer to;

    /**
     * token
     */
    private String token;

    private String step;

    private Boolean encrypt;

    public String toJSONString() {
        super.setAction(super.getAction().toUpperCase());
        return JSON.toJSONString(this);
    }
}
