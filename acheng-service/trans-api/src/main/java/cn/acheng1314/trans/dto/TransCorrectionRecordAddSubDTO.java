package cn.acheng1314.trans.dto;

import lombok.Data;

import java.io.Serializable;

@Data
public class TransCorrectionRecordAddSubDTO implements Serializable {
    /**
     * 翻译机请求标识
     */
    private String seq;

    /**
     * 请求翻译类型 ASR - TT - TTS
     */
    private String type;
}