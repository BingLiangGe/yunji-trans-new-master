package cn.acheng1314.trans.vo;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class TransAsyncSubTaskPageVO implements Serializable {

    /**
     * 数据库主键
     */
    private String id;

    /**
     * 文件OSS地址
     */
    private String txtOssUrl;

    /**
     * 文件名称
     */
    private String fileName;

    /**
     * 状态值
     */
    private String status;

    /**
     * 状态描述
     */
    private String statusDesc;

    /**
     * 翻译语言id
     */
    private Integer languageId;

    /**
     * 源语言id
     */
    private Integer sourceLangId;

    /**
     * 是否为转写后生成的文件
     */
    private Boolean isTransferTxt;

    /**
     * 文件大小
     */
    private String fileSize;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 修改时间
     */
    private LocalDateTime updateTime;
}
