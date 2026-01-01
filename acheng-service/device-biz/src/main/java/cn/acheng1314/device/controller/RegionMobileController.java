package cn.acheng1314.device.controller;

import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.user.dto.RegionMobileDisableDTO;
import cn.acheng1314.user.feign.RemoteRegionMobileApi;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 渠道绑定外部手机号
 */
@RestController
@RequestMapping("/region/mobile")
public class RegionMobileController {

    @Autowired
    private RemoteRegionMobileApi remoteRegionMobileApi;

    /**
     * 禁用/解禁
     * @param dto
     * @return
     */
    @PostMapping("/disableMobile")
    public ResponseWrap<Void> disableMobile(@Validated @RequestBody RegionMobileDisableDTO dto){
        return remoteRegionMobileApi.disableMobile(dto);
    }
}
