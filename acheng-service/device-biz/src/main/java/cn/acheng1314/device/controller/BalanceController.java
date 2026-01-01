package cn.acheng1314.device.controller;

import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.device.dto.skydrive.GetSkyDriveBalanceDTO;
import cn.acheng1314.device.dto.skydrive.SkydriveBalancePageDTO;
import cn.acheng1314.device.dto.voice.GetVoiceBalanceDTO;
import cn.acheng1314.device.dto.voice.VoiceBalancePageDTO;
import cn.acheng1314.device.entity.DeviceSkydriveBalance;
import cn.acheng1314.device.entity.DeviceVoiceBalance;
import cn.acheng1314.device.service.IDeviceSkydriveBalanceService;
import cn.acheng1314.device.service.IDeviceVoiceBalanceService;
import cn.acheng1314.device.vo.DeviceSkydriveBalanceVo;
import cn.acheng1314.device.vo.DeviceVoiceBalancePageVo;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/balance")
@Api("余额查询控制器")
public class BalanceController {

    @Autowired
    private IDeviceSkydriveBalanceService deviceSkydriveBalanceService;

    @Autowired
    private IDeviceVoiceBalanceService deviceVoiceBalanceService;

    @ApiOperation(value = "分页查询网盘余额记录")
    @PostMapping("/skydrive/page")
    public ResponseWrap<PageVo<DeviceSkydriveBalanceVo>> skydrivePage(@Validated @RequestBody SkydriveBalancePageDTO dto) {
        return deviceSkydriveBalanceService.findPage(dto);
    }

    @ApiOperation(value = "根据设备识别号和渠道查询网盘余额")
    @PostMapping("/skydrive/queryByTagAndChannel")
    public ResponseWrap<DeviceSkydriveBalance> queryByTagAndChannel(@Validated @RequestBody GetSkyDriveBalanceDTO dto) {
        return deviceSkydriveBalanceService.queryByTagAndChannel(dto);
    }

    @ApiOperation(value = "根据设备识别号查询网盘余额")
    @GetMapping("/skydrive/queryBalancesByTag/{deviceTag}")
    public ResponseWrap<List<DeviceSkydriveBalance>> querySkydriveBalancesByTag(@PathVariable(name = "deviceTag") String deviceTag) {
        return deviceSkydriveBalanceService.queryBalancesByTag(deviceTag);
    }

    @ApiOperation(value = "分页查询语音包余额记录")
    @PostMapping("/voice/page")
    public ResponseWrap<PageVo<DeviceVoiceBalancePageVo>> voicePage(@Validated @RequestBody VoiceBalancePageDTO dto) {
        return deviceVoiceBalanceService.findPage(dto);
    }

    @ApiOperation(value = "根据设备识别号和渠道查询语音包余额")
    @PostMapping("/voice/queryByTagAndChannel")
    public ResponseWrap<DeviceVoiceBalance> queryByTagAndChannel(@Validated @RequestBody GetVoiceBalanceDTO dto) {
        return deviceVoiceBalanceService.queryByTagAndChannel(dto);
    }

    @ApiOperation(value = "根据设备识别号查询语音包余额")
    @GetMapping("/voice/queryBalancesByTag/{deviceTag}")
    public ResponseWrap<List<DeviceVoiceBalance>> queryVoiceBalancesByTag(@PathVariable(name = "deviceTag") String deviceTag) {
        return deviceVoiceBalanceService.queryBalancesByTag(deviceTag);
    }
}
