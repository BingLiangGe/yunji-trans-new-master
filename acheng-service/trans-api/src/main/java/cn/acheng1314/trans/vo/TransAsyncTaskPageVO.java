package cn.acheng1314.trans.vo;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
public class TransAsyncTaskPageVO implements Serializable {
    /**
     * 任务编号
     */
    private String taskNo;

    /**
     * 音频OSS地址
     */
    private String voiceOssUrl;

    /**
     * 文件名称
     */
    private String fileName;

    /**
     * 状态值
     */
    private Integer status;

    /**
     * 语言id
     */
    private Integer languageId;

    /**
     * 状态描述
     */
    private String statusDesc;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 修改时间
     */
    private LocalDateTime updateTime;
}
