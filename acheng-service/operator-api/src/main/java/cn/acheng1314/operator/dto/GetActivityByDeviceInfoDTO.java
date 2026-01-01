package cn.acheng1314.operator.dto;

import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * 根据设备信息，获取可参与活动信息包装类
 */
@Data
public class GetActivityByDeviceInfoDTO implements Serializable {

    /**
     * 设备是否激活 true:是，false:未激活
     */
    @NotNull(message = "设备是否激活状态不能为空")
    private Boolean deviceIsActivate;

    /**
     * 设备编号
     */
    @NotNull(message = "设备编号不能为空")
    private String deviceTag;

    /**
     * 渠道id
     */
    @NotNull(message = "渠道id不能为空")
    private Integer regionId;

    /**
     * 设备型号id
     */
    @NotNull(message = "设备型号id不能为空")
    private Integer deviceTypeId;
}
