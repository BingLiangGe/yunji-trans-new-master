package cn.acheng1314.device.dto;

import cn.acheng1314.device.entity.ActiveDevice;
import cn.acheng1314.device.entity.Device;
import cn.acheng1314.device.entity.DeviceType;
import lombok.Data;

/**
 * DeviceDetailDTO 设备详细信息dto
 * <p>
 * Created by mike on 2025/04/22
 */
@Data
public class DeviceDetailDTO {

    /**
     * 云管家设备信息
     **/
    private Device device;

    /**
     * 设备类型
     */
    private DeviceType deviceType;

    /**
     * 设备激活信息
     */
    private ActiveDevice activeDevice;

    /**
     * 渠道信息
     */
    private Object region;
}
