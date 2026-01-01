package cn.acheng1314.device.vo;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 批次信息
 */
@Data
public class QaBatchPageVO implements Serializable {

    /**
     * 批次号
     */
    private String batchId;

    /**
     * 工厂名称
     */
    private String factoryName;

    /**
     * 设备类型名称
     */
    private String deviceTypeName;

    /**
     * 录入人
     */
    private String testOperator;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;
}
