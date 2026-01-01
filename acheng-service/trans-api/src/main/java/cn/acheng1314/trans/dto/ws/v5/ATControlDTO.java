package cn.acheng1314.trans.dto.ws.v5;

import com.alibaba.fastjson.JSON;
import lombok.Data;

import java.io.Serializable;

/**
 * AT请求与响应传输实体
 */
@Data
public class ATControlDTO extends BaseControlDTO implements Serializable {

    /**
     * 标记，在上送asr会有START/DOING/END类型
     */
    private String flag;

    /**
     * asr音频流格式 例如（wav, pcm, ogg_opus）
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
     * 是否需要动态修正
     */
    private Boolean dc;

    /**
     * 是否是asr的最终结果
     */
    private Boolean isLast;

    public String toJSONString() {
        super.setAction(super.getAction().toUpperCase());
        return JSON.toJSONString(this);
    }

}