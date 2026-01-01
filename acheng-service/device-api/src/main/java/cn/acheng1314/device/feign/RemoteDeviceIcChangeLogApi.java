package cn.acheng1314.device.feign;

import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.device.dto.DeviceIcChangeLogPageDTO;
import cn.acheng1314.device.vo.DeviceIcChangeLogPageVO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(contextId = "remoteDeviceIcChangeLogApi", value = "acheng-device")
public interface RemoteDeviceIcChangeLogApi {

    @PostMapping("device/ic/change/log/getPage")
    ResponseWrap<PageVo<DeviceIcChangeLogPageVO>> getPage(@RequestBody DeviceIcChangeLogPageDTO dto);
}
