package cn.acheng1314.app.controller;

import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.app.security.core.pojo.UserPrincipal;
import cn.acheng1314.device.dto.DevicePushMsgPageDTO;
import cn.acheng1314.device.dto.DevicePushMsgUpdateDTO;
import cn.acheng1314.device.feign.RemoteDevicePushMsgApi;
import cn.acheng1314.device.vo.DevicePushMsgVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("device/push/msg")
public class DevicePushMsgController {

    @Autowired
    private RemoteDevicePushMsgApi remoteDevicePushMsgApi;

    @PostMapping("/getMsg")
    ResponseWrap<PageVo<DevicePushMsgVO>> getMsg(@RequestBody DevicePushMsgPageDTO dto, @AuthenticationPrincipal UserPrincipal userPrincipal){
        dto.setUserId(userPrincipal.getUserId());
        return remoteDevicePushMsgApi.getMsg(dto);
    }

    @PostMapping("/updateStatus")
    ResponseWrap<Void> updateStatus(@RequestBody DevicePushMsgUpdateDTO dto){
        return remoteDevicePushMsgApi.updateStatus(dto);
    }
}
