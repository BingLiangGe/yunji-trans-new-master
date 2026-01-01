package cn.acheng1314.trans.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@Builder(toBuilder = true)
@AllArgsConstructor
@NoArgsConstructor
public class StringMsgDTO implements Serializable {

    /**
     * 传输内容，tts的时候 这里是HEX字符串
     */
    private String data;

    private Long fromId;

    private Long toId;

    /**
     * 快捷用语data
     */
    private String quickData;

    /**
     * 语言顺序
     */
    private Integer segId;

    /**
     * 源语言
     */
    private String aim;

    /**
     * 是否已经修正完成
     */
    private Boolean partial;
}
