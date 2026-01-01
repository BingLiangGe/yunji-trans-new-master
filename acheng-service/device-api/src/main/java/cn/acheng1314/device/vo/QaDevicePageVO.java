package cn.acheng1314.device.vo;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * qa设备
 */
@Data
public class QaDevicePageVO implements Serializable {

    /**
     * 设备id
     */
    private Long id;

    /**
     * 设备BLE
     */
    private String ble;

    /**
     * 工厂id
     */
    private String factoryName;

    /**
     * 工厂id
     */
    private String deviceTypeName;


    /**
     * 批次id
     */
    private String batchId;

    /**
     * 测试操作人
     */
    private String testOperator;

    /**
     * 生产操作人
     */
    private String releaseOperator;

    /**
     * 状态 0-测试， 1-生产
     */
    private Integer status;

    /**
     * 测试时间
     */
    private LocalDateTime testCreateTime;

    /**
     * 更新时间
     */
    private LocalDateTime releaseCreateTime;
}
