package cn.acheng1314.device.feign;

import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.device.dto.DeviceSdkVersionAddDTO;
import cn.acheng1314.device.dto.DeviceSdkVersionPageDTO;
import cn.acheng1314.device.dto.DeviceSdkVersionUpdateDTO;
import cn.acheng1314.device.vo.DeviceSdkVersionVO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * 设备sdk信息
 */
@FeignClient(contextId = "remoteDeviceSdkVersionApi", value = "acheng-device")
public interface RemoteDeviceSdkVersionApi {

    @PostMapping("/device/sdk/addVersion")
    ResponseWrap<Void> addVersion(@Validated @RequestBody DeviceSdkVersionAddDTO dto);

    @PostMapping("/device/sdk/updateVersion")
    ResponseWrap<Void> updateVersion(@Validated @RequestBody DeviceSdkVersionUpdateDTO dto);

    @PostMapping("/device/sdk/page")
    ResponseWrap<PageVo<DeviceSdkVersionVO>> page(@Validated @RequestBody DeviceSdkVersionPageDTO dto);

    @GetMapping("/device/sdk/get/{version}/{regionId}")
    ResponseWrap<DeviceSdkVersionVO> get(@PathVariable("version") String version, @PathVariable("regionId") Integer regionId);
}
