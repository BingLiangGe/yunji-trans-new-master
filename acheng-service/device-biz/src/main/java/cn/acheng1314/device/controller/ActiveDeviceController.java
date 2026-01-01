package cn.acheng1314.device.controller;

import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import acheng1314.cn.util.Assert;
import cn.acheng1314.device.dto.*;
import cn.acheng1314.device.entity.ActiveDevice;
import cn.acheng1314.device.entity.Device;
import cn.acheng1314.device.service.IActiveDeviceService;
import cn.acheng1314.device.service.IDeviceService;
import cn.acheng1314.device.service.IDeviceSkydriveBalanceService;
import cn.acheng1314.device.vo.ActiveDeviceVO;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.SneakyThrows;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;

/**
 * 激活设备控制器
 */
@RestController
@RequestMapping("/activeDevice")
@Api("激活设备控制器")
public class ActiveDeviceController {

    @Autowired
    private IActiveDeviceService activeDeviceService;

    @Autowired
    private IDeviceSkydriveBalanceService deviceSkydriveBalanceService;

    @Autowired
    private IDeviceService deviceService;

    @SneakyThrows
    @PostMapping("/active")
    @ApiOperation("激活设备，无需用户")
    public ResponseWrap<Boolean> activeDevice(@Validated @RequestBody DoDeviceActiveDTO dto, HttpServletRequest request) {
        Device device = deviceService.getOne(Wrappers.<Device>lambdaQuery().eq(Device::getTag, dto.getDeviceTag()));
        //未查询到入库设备，返回错误信息
        Assert.check(null == device, "激活设备失败，未找到对应设备！");
        // 获取ip地址
        Boolean result = activeDeviceService.activeDevice(dto, device);
        if (result) {
            //添加到ip记录表
//            activeDeviceService.activeIpRecord(dto.getDeviceTag(), request);
//            //初始化网盘、优惠券、语音包
//            deviceSkydriveBalanceService.addBalanceByDeviceActive(device);
            //添加激活后优惠劵信息
//            deviceCouponRelService.addActiveCouponRel(device);
            return ResponseWrap.<Boolean>instance().wrap(true, "设备激活成功！");
        }
        return ResponseWrap.<Boolean>instance().initHttpCode(HttpStatus.BAD_REQUEST, "设备激活失败！");
    }

    @PostMapping("/bind")
    @ApiOperation("绑定设备")
    public ResponseWrap<Boolean> bind(@Validated @RequestBody DeviceUserDTO dto) {

        Boolean result = activeDeviceService.bind(dto);
        if (result) {
            return ResponseWrap.<Boolean>instance().wrap(true, "设备绑定成功！");
        }
        return ResponseWrap.<Boolean>instance().initHttpCode(HttpStatus.BAD_REQUEST, "设备绑定失败！");
    }

    @PostMapping("/unbind")
    @ApiOperation("解绑设备")
    public ResponseWrap<Boolean> unbind(@Validated @RequestBody DeviceUserDTO dto) {

        Boolean result = activeDeviceService.unbind(dto);
        if (result) {
            return ResponseWrap.<Boolean>instance().wrap(true, "设备解绑成功！");
        }
        return ResponseWrap.<Boolean>instance().initHttpCode(HttpStatus.BAD_REQUEST, "设备解绑失败！");
    }


    @PostMapping("/page")
    @ApiOperation("分页查询已激活设备")
    public ResponseWrap<PageVo<ActiveDeviceVO>> page(@Validated @RequestBody ActiveDevicePageDTO dto) {
        return activeDeviceService.pageActiveDevice(dto);
    }

    @PostMapping("/changeRegion")
    @ApiOperation("切换渠道")
    public ResponseWrap<Boolean> changeRegion(@Validated @RequestBody ActiveDeviceRegionDTO dto) {
        return activeDeviceService.changeRegion(dto);
    }


    @PostMapping("/changeUse")
    @ApiOperation("切换渠道")
    public ResponseWrap<Boolean> changeUse(@Validated @RequestBody ActiveDeviceUseDTO dto) {
        return activeDeviceService.changeUse(dto);
    }

    @PostMapping("/getDeviceByTag")
    @ApiOperation("根据ID查找激活的设备")
    public ResponseWrap<ActiveDevice> getDeviceByTag(@Validated @RequestBody GetDeviceByTagDTO dto) {
        return ResponseWrap.<ActiveDevice>instance().wrap(activeDeviceService.getDeviceByTag(dto), "获取激活设备成功！");
    }

    @ApiOperation("修改设备使用情况，并添加日志")
    @PostMapping("/changeDeviceUseAndAddLog")
    public ResponseWrap changeDeviceUseAndAddLog(@Validated @RequestBody ActiveDevice activeDevice) {
        return activeDeviceService.changeDeviceUseAndAddLog(activeDevice);
    }


}
