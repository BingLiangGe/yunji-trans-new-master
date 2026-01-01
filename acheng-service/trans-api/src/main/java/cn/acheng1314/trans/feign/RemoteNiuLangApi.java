package cn.acheng1314.trans.feign;

import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.trans.dto.*;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseBody;

/**
 * 小牛语言服务
 */
@FeignClient(contextId = "remoteNiuLangService", value = "acheng-trans")
public interface RemoteNiuLangApi {
    @PostMapping("/lang/niu/add")
    @ResponseBody
    ResponseWrap add(@Validated @RequestBody TransLangNiuDTO dto);

    @PostMapping("/lang/niu/update")
    @ResponseBody
    ResponseWrap update(@Validated @RequestBody UpdateTransLangNiuDTO dto);

    @PostMapping("/lang/niu/del")
    @ResponseBody
    ResponseWrap del(@Validated @RequestBody DelNiuLangDTO dto);

    @PostMapping("/lang/niu/page")
    @ResponseBody
    ResponseWrap listByPage(@Validated @RequestBody NiuLangPageDTO dto);
}
