package cn.acheng1314.trans.vo;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * @Title:
 * @Author: X-TAN
 * @Date: 2020/7/3 15:10
 */
@Data
public class AsyncTaskVoiceUseRecordPageVO implements Serializable {

    /**
     * 设备编号
     */
    private String deviceTag;

    /**
     * 语言id
     */
    private Integer languageId;

    /**
     * 文件名称
     */
    private String fileName;

    /**
     *  时间（分钟）
     */
    private BigDecimal time;

    /**
     * 状态描述
     */
    private String statusDesc;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

}
