package cn.acheng1314.admin.controller;

import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.device.dto.skydrive.SkydriveBalancePageDTO;
import cn.acheng1314.device.dto.voice.VoiceBalancePageDTO;
import cn.acheng1314.device.feign.RemoteBalanceApi;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Api(tags = "设备余额")
@RequestMapping("/balance")
public class BalanceController {

    @Autowired
    private RemoteBalanceApi remoteBalanceApi;

    @ApiOperation(value = "分页查询网盘余额记录")
    @PostMapping("/skydrive/page")
    public ResponseWrap skydrivePage(@Validated @RequestBody SkydriveBalancePageDTO dto) {
        return remoteBalanceApi.skydrivePage(dto);
    }

    @ApiOperation(value = "分页查询语音包余额记录")
    @PostMapping("/voice/page")
    public ResponseWrap voicePage(@Validated @RequestBody VoiceBalancePageDTO dto) {
        return remoteBalanceApi.voicePage(dto);
    }

}
