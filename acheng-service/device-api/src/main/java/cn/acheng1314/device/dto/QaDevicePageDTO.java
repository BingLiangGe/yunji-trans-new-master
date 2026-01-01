package cn.acheng1314.device.dto;

import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.time.LocalDateTime;

@Data
public class QaDevicePageDTO implements Serializable {

    @NotNull(message = "pageNum不能为空")
    private Long pageNum;

    @NotNull(message = "pageSize不能为空")
    private Long pageSize;

    /**
     * 工厂名称
     */
    private String factoryId;

    /**
     * 设备类型id
     */
    private String deviceTypeId;

    /**
     * 测试入库操作人
     */
    private String testOperator;

    /**
     * 生产入库操作人
     */
    private String releaseOperator;

    /**
     * 批次号
     */
    private String batchId;

    /**
     * 测试入库开始时间
     */
    private LocalDateTime testBeginTime;

    /**
     * 测试入库结束时间
     */
    private LocalDateTime testEndTime;

    /**
     * 生产入库开始时间
     */
    private LocalDateTime releaseBeginTime;

    /**
     * 生产入库结束时间
     */
    private LocalDateTime releaseEndTime;

    /**
     * 状态 0-测试 1-生产
     */
    private Integer status;

    /**
     * 设备ble
     */
    private String ble;

}
