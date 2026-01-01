package cn.acheng1314.app.controller;

import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.app.security.core.pojo.UserPrincipal;
import cn.acheng1314.device.dto.DeviceCloudFolderQueryDTO;
import cn.acheng1314.device.dto.DeviceCloudFolderRenameDTO;
import cn.acheng1314.device.entity.DeviceCloudFile;
import cn.acheng1314.device.feign.RemoteDeviceCloudFolderApi;
import cn.acheng1314.device.vo.DeviceCloudFolderVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;

@RestController
@RequestMapping("device/cloud/folder")
public class DeviceCloudFolderController {

    @Autowired
    private RemoteDeviceCloudFolderApi remoteDeviceCloudFolderApi;

    @PostMapping("/rename")
    public ResponseWrap<Void> rename(@RequestBody DeviceCloudFolderRenameDTO dto, @AuthenticationPrincipal UserPrincipal userPrincipal){
        dto.setUserId(userPrincipal.getUserId());
        return remoteDeviceCloudFolderApi.rename(dto);
    }

    @PostMapping("/del")
    public ResponseWrap<Void> del(@RequestBody DeviceCloudFolderRenameDTO dto, @AuthenticationPrincipal UserPrincipal userPrincipal){
        dto.setUserId(userPrincipal.getUserId());
        return remoteDeviceCloudFolderApi.del(dto);
    }

    @PostMapping("/getFolder")
    public ResponseWrap<PageVo<DeviceCloudFolderVO>> getFolder(@RequestBody DeviceCloudFolderQueryDTO dto, @AuthenticationPrincipal UserPrincipal userPrincipal){
        dto.setUserId(userPrincipal.getUserId());
        return  remoteDeviceCloudFolderApi.getFolder(dto);
    }

    @PostMapping("nextLevelFile")
    public ResponseWrap<PageVo<DeviceCloudFile>> nextLevelFile(@RequestBody DeviceCloudFolderQueryDTO dto, @AuthenticationPrincipal UserPrincipal userPrincipal){
        dto.setUserId(userPrincipal.getUserId());
        return remoteDeviceCloudFolderApi.nextLevelFile(dto);
    }
}
