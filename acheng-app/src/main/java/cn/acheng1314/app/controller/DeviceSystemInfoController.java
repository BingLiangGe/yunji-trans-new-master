package cn.acheng1314.app.controller;

import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.device.dto.DeviceSystemInfoAddDTO;
import cn.acheng1314.device.feign.RemoteDeviceSystemInfoApi;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;

@RequestMapping("device/system/info")
@RestController
public class DeviceSystemInfoController {

    @Autowired
    private RemoteDeviceSystemInfoApi remoteDeviceSystemInfoApi;

    @PostMapping("/add")
    public ResponseWrap<Void> add(@RequestBody @Valid DeviceSystemInfoAddDTO dto) {
        return remoteDeviceSystemInfoApi.add(dto);
    }
}
