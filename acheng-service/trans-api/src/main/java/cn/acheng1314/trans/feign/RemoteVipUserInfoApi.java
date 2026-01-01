package cn.acheng1314.trans.feign;

import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.device.entity.PayInfo;
import cn.acheng1314.trans.dto.VipUserQueryByRegionDTO;
import cn.acheng1314.trans.entity.TransVipUserInfo;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(contextId = "remoteVipUserInfoApi", value = "acheng-trans")
public interface RemoteVipUserInfoApi {

    @PostMapping("vip/user/info/openVip")
    ResponseWrap<Void> openVip(@RequestBody PayInfo payInfo);

    @GetMapping("vip/user/info/getByDeviceTag/{deviceTag}")
    ResponseWrap<TransVipUserInfo> getByDeviceTag(@PathVariable("deviceTag") String deviceTag);

    @GetMapping("vip/user/info/getByRegionId")
    ResponseWrap<TransVipUserInfo> getByRegion(@RequestBody VipUserQueryByRegionDTO dto);
}
