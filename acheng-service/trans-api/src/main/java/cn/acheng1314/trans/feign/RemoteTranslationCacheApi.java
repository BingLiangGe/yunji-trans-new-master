package cn.acheng1314.trans.feign;

import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.trans.dto.RealTimeTransferTranslatorCacheUpdateDTO;
import cn.acheng1314.trans.dto.RegionChannelCacheUpdateDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseBody;

/**
 * @Title:
 * @Author: X-TAN
 * @Date: 2020/5/18 11:09
 */
@FeignClient(contextId = "remoteTranslationCacheApi", value = "acheng-trans")
public interface RemoteTranslationCacheApi {

    @PostMapping("translation/cache/refresh")
    @ResponseBody
    ResponseWrap<Void> refresh();

    @PostMapping("translation/cache/regionChannelUpdate")
    @ResponseBody
    ResponseWrap<Void> regionChannelUpdate(@RequestBody RegionChannelCacheUpdateDTO dto);


    @PostMapping("translation/cache/changeRealTimeTransferTranslator")
    @ResponseBody
    ResponseWrap<Boolean> changeRealTimeTransferTranslator(@RequestBody @Validated RealTimeTransferTranslatorCacheUpdateDTO dto);

    @PostMapping("translation/cache/realTimeTransferTranslator")
    @ResponseBody
    ResponseWrap<String> realTimeTransferTranslator();
}
