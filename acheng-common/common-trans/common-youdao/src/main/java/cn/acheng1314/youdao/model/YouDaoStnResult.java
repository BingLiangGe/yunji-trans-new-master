package cn.acheng1314.youdao.model;

import lombok.Data;

import java.io.Serializable;

/**
 * 有道实时转写 结果
 */
@Data
public class YouDaoStnResult implements Serializable {

    /**
     * transPattern : stream
     * segId : 0
     * bg : 600
     * context : 你
     * from : zh-CHS
     * tranContent : you
     * to : en
     * partial : true
     * ed : 720
     */

    private String transPattern;
    private Integer segId;
    private Integer bg;
    private String context;
    private String from;
    private String tranContent;
    private String to;
    private Boolean partial;
    private Integer ed;


}
