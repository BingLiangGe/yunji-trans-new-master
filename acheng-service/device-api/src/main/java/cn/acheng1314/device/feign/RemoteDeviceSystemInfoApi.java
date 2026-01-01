package cn.acheng1314.device.feign;

import acheng1314.cn.exceptions.ValidFailedException;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.device.dto.DeviceSystemInfoAddDTO;
import cn.acheng1314.device.dto.DeviceSystemInfoDTO;
import cn.acheng1314.device.dto.DeviceSystemInfoUpdateDTO;
import cn.acheng1314.device.entity.DeviceSystemInfo;
import cn.acheng1314.device.vo.DeviceSystemInfoQueryVO;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(contextId = "remoteDeviceSystemInfoApi", value = "acheng-device")
public interface RemoteDeviceSystemInfoApi {

    @PostMapping("device/system/info/getByDeviceTag")
    ResponseWrap<DeviceSystemInfoQueryVO> getByDeviceTag(@RequestBody DeviceSystemInfoDTO dto);

    @PostMapping("device/system/info/add")
    ResponseWrap<Void> add(@RequestBody DeviceSystemInfoAddDTO dto) throws ValidFailedException;

    @PostMapping("device/system/info/update")
    ResponseWrap<Void> update(@RequestBody DeviceSystemInfoUpdateDTO dto);
}
