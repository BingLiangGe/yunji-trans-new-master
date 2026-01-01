package cn.acheng1314.admin.controller;

import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.device.dto.DeviceIcChangeLogPageDTO;
import cn.acheng1314.device.feign.RemoteDeviceIcChangeLogApi;
import cn.acheng1314.device.vo.DeviceIcChangeLogPageVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/device/ic/change/log")
public class DeviceIcChangeLogController {

    @Autowired
    private RemoteDeviceIcChangeLogApi remoteDeviceIcChangeLogApi;

    @PostMapping("/getPage")
    public ResponseWrap<PageVo<DeviceIcChangeLogPageVO>> getPage(@RequestBody DeviceIcChangeLogPageDTO dto){
        return remoteDeviceIcChangeLogApi.getPage(dto);
    }

}
