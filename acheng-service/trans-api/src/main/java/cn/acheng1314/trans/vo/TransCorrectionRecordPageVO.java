package cn.acheng1314.trans.vo;

import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * @Title:
 * @Author: X-TAN
 * @Date: 2020/6/12 13:33
 */
@Data
public class TransCorrectionRecordPageVO implements Serializable {

    /**
     * 翻译修正记录id
     */
    private Integer id;

    /**
     * 日志id
     */
    private String logId;

    /**
     * 类型
     */
    private String type;

    /**
     * 处理状态
     */
    private Boolean status;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 修改时间
     */
    private LocalDateTime updateTime;

    /**
     * 原始内容
     */
    private String soucreContent;

    /**
     * 翻译目标文本内容
     */
    private String targetContent;
}
