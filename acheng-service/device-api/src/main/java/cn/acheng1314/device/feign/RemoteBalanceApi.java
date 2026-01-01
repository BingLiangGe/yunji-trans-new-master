package cn.acheng1314.device.feign;

import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.device.dto.skydrive.GetSkyDriveBalanceDTO;
import cn.acheng1314.device.dto.voice.GetVoiceBalanceDTO;
import cn.acheng1314.device.dto.skydrive.SkydriveBalancePageDTO;
import cn.acheng1314.device.dto.voice.VoiceBalancePageDTO;
import cn.acheng1314.device.entity.DeviceSkydriveBalance;
import cn.acheng1314.device.entity.DeviceVoiceBalance;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 余额服务
 */
@FeignClient(contextId = "remoteBalanceApi", value = "acheng-device")
public interface RemoteBalanceApi {

    /**
     * 分页查询网盘余额记录
     */
    @PostMapping("/balance/skydrive/page")
    @ResponseBody
    ResponseWrap skydrivePage(@Validated @RequestBody SkydriveBalancePageDTO dto);


    /**
     * 根据设备识别号查询网盘余额列表
     *
     * @param deviceTag
     * @return
     */
    @GetMapping("/balance/skydrive/queryBalancesByTag/{deviceTag}")
    ResponseWrap<List<DeviceSkydriveBalance>> querySkydriveBalancesByTag(@PathVariable(name = "deviceTag") String deviceTag);


    /**
     * 根据设备识别号和渠道查询网盘余额
     *
     * @param dto
     * @return
     */
    @PostMapping("/balance/skydrive/queryByTagAndChannel")
    ResponseWrap<DeviceSkydriveBalance> queryByTagAndChannel(@Validated @RequestBody GetSkyDriveBalanceDTO dto);


    /**
     * 根据设备识别号和渠道查询语音包余额
     *
     * @param dto
     * @return
     */
    @PostMapping("/balance/voice/queryByTagAndChannel")
    ResponseWrap<DeviceVoiceBalance> queryByTagAndChannel(@Validated @RequestBody GetVoiceBalanceDTO dto);

    /**
     * 根据设备识别号查询语音包余额列表
     *
     * @param deviceTag
     * @return
     */
    @GetMapping("/balance/voice/queryBalancesByTag/{deviceTag}")
    ResponseWrap<List<DeviceVoiceBalance>> queryVoiceBalancesByTag(@PathVariable(name = "deviceTag") String deviceTag);

    /**
     * 分页查询语音包余额记录
     *
     * @param dto
     * @return
     */
    @PostMapping("/balance/voice/page")
    @ResponseBody
    ResponseWrap voicePage(@Validated @RequestBody VoiceBalancePageDTO dto);

}