package cn.acheng1314.trans.controller;

import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.trans.cache.ChannelDeviceRegionCache;
import cn.acheng1314.trans.cache.OssEndpointUrlCache;
import cn.acheng1314.trans.cache.ProjectCache;
import cn.acheng1314.trans.cache.RealTimeTransferCache;
import cn.acheng1314.trans.dto.RealTimeTransferTranslatorCacheUpdateDTO;
import cn.acheng1314.trans.dto.RegionChannelCacheUpdateDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * @Title:
 * @Author: X-TAN
 * @Date: 2020/5/18 10:40
 */
@RestController
@RequestMapping("translation/cache")
public class TranslationCacheController {

    @Autowired
    private ProjectCache projectCache;

    @Autowired
    private ChannelDeviceRegionCache channelDeviceRegionCache;

    @Autowired
    private RealTimeTransferCache realTimeTransferCache;

    @Autowired
    private OssEndpointUrlCache ossEndpointUrlCache;

    /**
     * @return
     */
    @PostMapping("refresh")
    public ResponseWrap<Void> refresh() {
        projectCache.refresh();
        return ResponseWrap.<Void>instance().ok();
    }

    /**
     * @return
     */
    @PostMapping("regionChannelUpdate")
    public ResponseWrap<Void> regionChannelUpdate(@RequestBody RegionChannelCacheUpdateDTO dto) {
        System.out.println("修改缓存成功");
        channelDeviceRegionCache.regionChannelUpdate(dto.getRegionId(), dto.getChannelIds());
        return ResponseWrap.<Void>instance().ok();
    }

    /**
     * 变更实时转写通道
     *
     * @param dto
     * @return
     */
    @PostMapping("changeRealTimeTransferTranslator")
    public ResponseWrap<String> changeRealTimeTransferTranslator(@RequestBody @Validated RealTimeTransferTranslatorCacheUpdateDTO dto) {
        realTimeTransferCache.changeTranslator(dto.getChannelCode());
        return ResponseWrap.<String>instance().ok(realTimeTransferCache.translatorName().name());
    }

    /**
     * 查询当前指定的实时转写通道
     *
     * @return
     */
    @PostMapping("realTimeTransferTranslator")
    public ResponseWrap<String> realTimeTransferTranslator() {
        return ResponseWrap.<String>instance().ok(realTimeTransferCache.translatorName().name());
    }

    @PostMapping("removeOssUrl/{regionId}")
    public ResponseWrap<Void> removeOssUrl(@PathVariable("regionId") String regionId) {
        ossEndpointUrlCache.remove(regionId);
        return ResponseWrap.<Void>instance().ok();
    }

}
