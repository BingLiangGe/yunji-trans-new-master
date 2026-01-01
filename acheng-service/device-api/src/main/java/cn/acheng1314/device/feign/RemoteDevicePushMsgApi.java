package cn.acheng1314.device.feign;

import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.device.dto.DevicePushMsgPageDTO;
import cn.acheng1314.device.dto.DevicePushMsgUpdateDTO;
import cn.acheng1314.device.vo.DevicePushMsgVO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(contextId = "remoteDevicePushMsgApi", value = "acheng-device")
public interface RemoteDevicePushMsgApi {

    @PostMapping("device/push/msg/getMsg")
    ResponseWrap<PageVo<DevicePushMsgVO>> getMsg(@RequestBody DevicePushMsgPageDTO dto);

    @PostMapping("device/push/msg/updateStatus")
    ResponseWrap<Void> updateStatus(@RequestBody DevicePushMsgUpdateDTO dto);
}
