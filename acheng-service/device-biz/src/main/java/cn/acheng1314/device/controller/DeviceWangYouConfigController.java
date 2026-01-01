package cn.acheng1314.device.controller;

import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.data.utils.LuaUtil;
import cn.acheng1314.device.config.RedisPrefixKey;
import cn.acheng1314.device.dto.WangYouConfigRenewalDTO;
import cn.acheng1314.device.entity.DeviceWangYouConfig;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;

@RestController
@RequestMapping("/device/wangYou/config")
public class DeviceWangYouConfigController {

    @Autowired
    private LuaUtil luaUtil;

    /**
     * 获取网优配置信息
     *
     * @return
     */
    @GetMapping("getConfig")
    public ResponseWrap<DeviceWangYouConfig> getConfig() {
        DeviceWangYouConfig wangYouConfig = luaUtil.getWangYouConfig(RedisPrefixKey.DEVICE_WANGYOU_CACHE, RedisPrefixKey.DEVICE_WANGYOU_USED_CACHE, RedisPrefixKey.DEVICE_WANGYOU_EX_CACHE);
        return ResponseWrap.<DeviceWangYouConfig>instance().ok(wangYouConfig);
    }

    /**
     * 续期
     *
     * @return
     */
    @PostMapping("renewal")
    public ResponseWrap<Void> renewal(@RequestBody @Validated WangYouConfigRenewalDTO dto) {
        luaUtil.renewalWangYouConfig(RedisPrefixKey.DEVICE_WANGYOU_EX_CACHE, dto.getImeis());
        return ResponseWrap.<Void>instance().ok();
    }

    /**
     * 回收
     *
     * @param imei 回收imeitoken使用权
     * @return
     */
    @GetMapping("recover/{imei}")
    public ResponseWrap<Void> recover(@PathVariable("imei") String imei) {
        if (StringUtils.isBlank(imei)) return ResponseWrap.<Void>instance().ok();
        luaUtil.recoverWangYouConfig(RedisPrefixKey.DEVICE_WANGYOU_CACHE, RedisPrefixKey.DEVICE_WANGYOU_USED_CACHE, RedisPrefixKey.DEVICE_WANGYOU_EX_CACHE, Collections.singletonList(imei));
        return ResponseWrap.<Void>instance().ok();
    }
}
