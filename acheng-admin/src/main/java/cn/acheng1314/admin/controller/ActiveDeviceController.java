package cn.acheng1314.admin.controller;

import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.device.dto.*;
import cn.acheng1314.device.feign.RemoteActiveDeviceApi;
import cn.acheng1314.device.vo.DeviceActivityVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 激活设备控制器
 */
@RestController
@RequestMapping("/activeDevice")
@Api(description = "激活设备控制器")
@AllArgsConstructor
public class ActiveDeviceController {

    private final RemoteActiveDeviceApi remoteActiveDeviceApi;

    @PostMapping("/active")
    @ApiOperation("激活设备，无需用户")
    public ResponseWrap<Boolean> activeDevice(@Validated @RequestBody DoDeviceActiveDTO dto) {
        return remoteActiveDeviceApi.activeDevice(dto);
    }

    @PostMapping("/bind")
    @ApiOperation("绑定设备")
    public ResponseWrap<Boolean> bind(@Validated @RequestBody DeviceUserDTO dto) {
        return remoteActiveDeviceApi.bind(dto);
    }

    @PostMapping("/unbind")
    @ApiOperation("解绑设备")
    public ResponseWrap<Boolean> unbind(@Validated @RequestBody DeviceUserDTO dto) {
        return remoteActiveDeviceApi.unbind(dto);
    }


    @PostMapping("/page")
    @ApiOperation("分页查询已激活设备")
    public ResponseWrap page(@Validated @RequestBody ActiveDevicePageDTO dto) {
        return remoteActiveDeviceApi.page(dto);
    }

    /**
     * 设备激活列表
     *
     * @param dto
     * @return
     */
    @PostMapping("/getDeviceActivityList")
    public ResponseWrap<PageVo<DeviceActivityVO>> getDeviceActivityList(@RequestBody DeviceUserWalletPageDTO dto) {
        return remoteActiveDeviceApi.getDeviceActivityList(dto);
    }

    @PostMapping("/changeRegion")
    @ApiOperation("切换渠道")
    public ResponseWrap<Boolean> changeRegion(@Validated @RequestBody ActiveDeviceRegionDTO dto) {
        return remoteActiveDeviceApi.changeRegion(dto);
    }

    @PostMapping("/changeUse")
    @ApiOperation("切换渠道")
    public ResponseWrap<Boolean> changeUse(@Validated @RequestBody ActiveDeviceUseDTO dto) {
        return remoteActiveDeviceApi.changeUse(dto);
    }

}
