package cn.acheng1314.device.feign;

import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.device.dto.*;
import cn.acheng1314.device.entity.ActiveDevice;
import cn.acheng1314.device.vo.DeviceActivityVO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * 已激活设备
 */
@FeignClient(contextId = "remoteActiveDeviceApi", value = "acheng-device")
public interface RemoteActiveDeviceApi {

    @PostMapping("/activeDevice/active")
    ResponseWrap<Boolean> activeDevice(@Validated @RequestBody DoDeviceActiveDTO dto);

    @PostMapping("/activeDevice/bind")
    ResponseWrap<Boolean> bind(@Validated @RequestBody DeviceUserDTO dto);

    @PostMapping("/activeDevice/unbind")
    ResponseWrap<Boolean> unbind(@Validated @RequestBody DeviceUserDTO dto);

    @PostMapping("/activeDevice/page")
    ResponseWrap page(@Validated @RequestBody ActiveDevicePageDTO dto);

    @PostMapping("/activeDevice/changeRegion")
    ResponseWrap<Boolean> changeRegion(@Validated @RequestBody ActiveDeviceRegionDTO dto);

    @PostMapping("/activeDevice/changeUse")
    ResponseWrap<Boolean> changeUse(@Validated @RequestBody ActiveDeviceUseDTO dto);

    @PostMapping("/activeDevice/getDeviceByTag")
    ResponseWrap<ActiveDevice> getDeviceByTag(@Validated @RequestBody GetDeviceByTagDTO dto);

    @PostMapping("/activeDevice/changeDeviceUseAndAddLog")
    ResponseWrap changeDeviceUseAndAddLog(@Validated @RequestBody ActiveDevice activeDevice);

    @PostMapping("/device/getDeviceActivityList")
    ResponseWrap<PageVo<DeviceActivityVO>> getDeviceActivityList(@RequestBody DeviceUserWalletPageDTO dto);
}
