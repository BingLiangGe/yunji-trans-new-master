package cn.acheng1314.trans.feign;

import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.trans.dto.*;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseBody;

/**
 * 区域不支持服务
 */
@FeignClient(contextId = "remoteTransNoSupportService", value = "acheng-trans")
public interface RemoteTransNoSupportApi {
    @PostMapping("/trans/nosupport/add")
    @ResponseBody
    ResponseWrap add(@Validated @RequestBody TransNoSupportDTO dto);

    @PostMapping("/trans/nosupport/update")
    @ResponseBody
    ResponseWrap update(@Validated @RequestBody UpdateTransNoSupportDTO dto);

    @PostMapping("/trans/nosupport/del")
    @ResponseBody
    ResponseWrap del(@Validated @RequestBody DelNoSupportDTO dto);

    @PostMapping("/trans/nosupport/page")
    @ResponseBody
    ResponseWrap listByPage(@Validated @RequestBody NoSupportPageDTO dto);
}
