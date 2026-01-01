package cn.acheng1314.trans.controller;

import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.device.dto.CloudManagerMatchUserDTO;
import cn.acheng1314.device.dto.GetDeviceByTagDTO;
import cn.acheng1314.device.entity.Device;
import cn.acheng1314.device.entity.PayInfo;
import cn.acheng1314.device.feign.RemoteCloudManagerDeviceApi;
import cn.acheng1314.device.feign.RemoteDeviceApi;
import cn.acheng1314.trans.dto.VipUserQueryByRegionDTO;
import cn.acheng1314.trans.entity.TransVipUserInfo;
import cn.acheng1314.trans.service.ITransVipUserInfoService;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RequestMapping("vip/user/info")
@RestController
public class VipUserInfoController {

    @Autowired
    private ITransVipUserInfoService transVipUserInfoService;

    @Autowired
    private RemoteDeviceApi remoteDeviceApi;

    @Autowired
    private RemoteCloudManagerDeviceApi remoteCloudManagerDeviceApi;

    @PostMapping("openVip")
    public ResponseWrap<Void> openVip(@RequestBody PayInfo payInfo) {
        transVipUserInfoService.openVip(payInfo);
        return ResponseWrap.<Void>instance().ok();
    }

    @GetMapping("/getByDeviceTag/{deviceTag}")
    public ResponseWrap<TransVipUserInfo> getByDeviceTag(@PathVariable("deviceTag") String deviceTag) {

        Device device = remoteDeviceApi.getDeviceByTag(GetDeviceByTagDTO.builder().deviceTag(deviceTag).build()).getData();

        CloudManagerMatchUserDTO userDTO = remoteCloudManagerDeviceApi.getByDevice(deviceTag).getData();

        if (null == device) {
            return ResponseWrap.<TransVipUserInfo>instance().ok();
        }
        if (null == userDTO) {
            return ResponseWrap.<TransVipUserInfo>instance().ok();
        }

        return ResponseWrap.<TransVipUserInfo>instance().ok(transVipUserInfoService.getOne(
                Wrappers.<TransVipUserInfo>lambdaQuery()
                        .eq(TransVipUserInfo::getRegionId, device.getRegionId())
                        .eq(TransVipUserInfo::getUserId, userDTO.getUserId())
                        .eq(TransVipUserInfo::getIsExpire, 0)));
    }

    @GetMapping("/getByRegionId")
    public ResponseWrap<TransVipUserInfo> getByRegionId(@RequestBody VipUserQueryByRegionDTO dto) {
        return ResponseWrap.<TransVipUserInfo>instance().ok(transVipUserInfoService.getOne(
                Wrappers.<TransVipUserInfo>lambdaQuery()
                        .eq(TransVipUserInfo::getUserId, dto.getUserId())
                        .eq(TransVipUserInfo::getRegionId, dto.getRegionId())
                        .eq(TransVipUserInfo::getIsExpire, 0)));
    }
}
