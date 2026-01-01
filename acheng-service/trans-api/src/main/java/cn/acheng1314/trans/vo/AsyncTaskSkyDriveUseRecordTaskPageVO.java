package cn.acheng1314.trans.vo;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * @Title:
 * @Author: X-TAN
 * @Date: 2020/7/3 15:10
 */
@Data
public class AsyncTaskSkyDriveUseRecordTaskPageVO implements Serializable {

    /**
     * 设备编号
     */
    private String deviceTag;

    /**
     * 转写编号
     */
    private String taskNo;

    /**
     * 文件名称
     */
    private String fileName;

    /**
     * 网盘大小（KB）
     */
    private String fileSize;

    /**
     * 状态值
     */
    private Integer status;

    /**
     * 状态描述
     */
    private String statusDesc;

    /**
     * 语言id
     */
    private Integer languageId;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;
}
