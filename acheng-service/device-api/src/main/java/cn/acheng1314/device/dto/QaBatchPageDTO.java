package cn.acheng1314.device.dto;

import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.time.LocalDateTime;

@Data
public class QaBatchPageDTO implements Serializable {

    @NotNull(message = "pageNum不能为空")
    private Long pageNum;

    @NotNull(message = "pageSize不能为空")
    private Long pageSize;

    /**
     * 工厂名称
     */
    private String factoryId;

    /**
     * 测试入库操作人
     */
    private String testOperator;

    /**
     * 批次号
     */
    private String batchId;

    /**
     * 设备类型id
     */
    private String deviceTypeId;

    /**
     * 测试入库开始时间
     */
    private LocalDateTime beginTime;

    /**
     * 测试入库结束时间
     */
    private LocalDateTime endTime;
}
