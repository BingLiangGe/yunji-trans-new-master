package cn.acheng1314.trans.dto.ws.v5;

import com.alibaba.fastjson.JSON;
import lombok.Data;

import java.io.Serializable;

/**
 * ASR请求与响应传输实体
 */
@Data
public class TTControlDTO extends BaseControlDTO implements Serializable {

    /**
     * 标记，在上送asr会有START/DOING/END类型
     */
    private String flag;

    /**
     * 源语言id
     */
    private Integer from;

    /**
     * 目标语言id
     */
    private Integer to;

    /**
     * 消息步骤
     */
    private String step;

    /**
     * token
     */
    private String token;

    private Boolean encrypt;

    public String toJSONString(){
        super.setAction(super.getAction().toUpperCase());
        return JSON.toJSONString(this);
    }

}