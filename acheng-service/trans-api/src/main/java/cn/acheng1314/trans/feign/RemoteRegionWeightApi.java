package cn.acheng1314.trans.feign;

import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.trans.dto.*;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseBody;

/**
 * 有道语言服务
 */
@FeignClient(contextId = "remoteRegionWeightService", value = "acheng-trans")
public interface RemoteRegionWeightApi {
    @PostMapping("/trans/weight/add")
    @ResponseBody
    ResponseWrap add(@Validated @RequestBody TransRegionWeightDTO dto);

    @PostMapping("/trans/weight/update")
    @ResponseBody
    ResponseWrap update(@Validated @RequestBody UpdateRegionWeightDTO dto);

    @PostMapping("/trans/weight/del")
    @ResponseBody
    ResponseWrap del(@Validated @RequestBody DelRegionWeightDTO dto);

    @PostMapping("/trans/weight/page")
    @ResponseBody
    ResponseWrap listByPage(@Validated @RequestBody RegionWeightPageDTO dto);
}
