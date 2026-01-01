package cn.acheng1314.trans.vo;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * @Title:
 * @Author: X-TAN
 * @Date: 2020/5/26 18:24
 */
@Data
public class TransTtsDefaultVO implements Serializable {

    private Integer id;

    private String langNameZh;

    private String langNameEn;

    private Integer ttTflag;

    private Integer ttsTflag;

    private Integer asrTflag;

    private String ttChannelName;

    private String ttsChannelName;

    private String asrChannelName;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
