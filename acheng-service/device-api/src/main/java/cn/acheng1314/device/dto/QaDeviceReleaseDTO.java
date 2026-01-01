package cn.acheng1314.device.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import java.io.Serializable;
import java.util.List;

@Data
public class QaDeviceReleaseDTO implements Serializable {

    /**
     * 工厂id
     */
    @NotBlank(message = "工厂id不能为空！")
    private String factoryId;

    /**
     * 设备类型id
     */
    @NotBlank(message = "设备类型id不能为空！")
    private String deviceTypeId;

    /**
     * 重要信息  多个 ble -> ic
     */
    @NotEmpty(message = "bleInfo不能为空")
    private List<QaDeviceReleaseSubDTO> bleInfo;

    /**
     * 设备bt（左）
     */
    @NotBlank(message = "deviceBtL不能为空")
    private String deviceBtL;
    /**
     * 设备bt（右）
     */
    @NotBlank(message = "deviceBtR不能为空")
    private String deviceBtR;

    /**
     * 测试信息
     */
    @NotBlank(message = "memo不能为空")
    private String memo;

    /**
     * 投放生产操作人名称
     */
    private String releaseOperator;
}
