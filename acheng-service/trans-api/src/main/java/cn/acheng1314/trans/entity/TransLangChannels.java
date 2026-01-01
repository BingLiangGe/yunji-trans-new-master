package cn.acheng1314.trans.entity;

import lombok.Data;

import java.io.Serializable;

/**
 * @Title: 翻译服务具体渠道对应表映射
 * @Author: X-TAN
 * @Date: 2020/4/10 22:19
 */
@Data
public class TransLangChannels implements Serializable {

    /**
     * 语言id
     */
    private Integer langId;

    /**
     * 语言中文描述
     */
    private String langNameZh;

    /**
     * 语种code
     */
    private String languageCode;

    /**
     * 音频文件名称
     */
    private String voiceName;

    /**
     * 声音类型 1-男声，2-女声
     */
    private Integer gender;
}