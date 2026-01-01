package cn.acheng1314.trans.vo;

import lombok.Data;
import org.apache.ibatis.annotations.Lang;

import java.io.Serializable;

/**
 * 翻译源配置类
 */
@Data
public class ResourceConfigVO implements Serializable {

    /**
     * 源语言编码
     */
    private String fromLang;
    /**
     * 目标语言编码
     */
    private String toLang;
    /**
     * 区域
     */
    private String region;

    /**
     * 区域权重
     */
    private Integer regionWeight;
    /**
     * 请求翻译类型文本翻译tt,合成tts,语音识别asr
     */
    private String action;
    /**
     * 声音名称
     */
    private String voice;
    /**
     * 性别，1男2女
     */
    private Integer gender;
    /**
     * 翻译平台通道
     */
    private Long tflag;

}
