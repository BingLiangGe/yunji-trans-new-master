package cn.acheng1314.device.feign;

import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.device.dto.WangYouConfigRenewalDTO;
import cn.acheng1314.device.entity.DeviceWangYouConfig;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(contextId = "remoteDeviceWangYouConfigApi", value = "acheng-device")
public interface RemoteDeviceWangYouConfigApi {

    @GetMapping("/device/wangYou/config/getConfig")
    ResponseWrap<DeviceWangYouConfig> getConfig();

    @PostMapping("/device/wangYou/config/renewal")
    ResponseWrap<Void> renewal(@RequestBody @Validated WangYouConfigRenewalDTO dto);

    @GetMapping("/device/wangYou/config/recover/{imei}")
    ResponseWrap<Void> recover(@PathVariable("imei") String imei);
}
