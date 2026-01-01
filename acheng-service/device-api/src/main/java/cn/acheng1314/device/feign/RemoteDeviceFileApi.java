package cn.acheng1314.device.feign;

import cn.acheng1314.device.dto.DeviceCloudFileInvokeDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * 设备云文件
 */
@FeignClient(contextId = "remoteDeviceFileApi", value = "acheng-device")
public interface RemoteDeviceFileApi {

    /**
     * 同步云文件
     * @param dto
     */
    @PostMapping("/device/cloud/file/invoke")
    void invoke(@RequestBody DeviceCloudFileInvokeDTO dto);
}
