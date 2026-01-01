package cn.acheng1314.trans.feign;

import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.trans.dto.*;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseBody;

/**
 * Google语言服务
 */
@FeignClient(contextId = "remoteGoogleLangService", value = "acheng-trans")
public interface RemoteGoogleLangApi {
    @PostMapping("/lang/google/add")
    @ResponseBody
    ResponseWrap add(@Validated @RequestBody TransLangGoogleDTO dto);

    @PostMapping("/lang/google/update")
    @ResponseBody
    ResponseWrap update(@Validated @RequestBody UpdateTransLangGoogleDTO dto);

    @PostMapping("/lang/google/del")
    @ResponseBody
    ResponseWrap del(@Validated @RequestBody DelGoogleLangDTO dto);

    @PostMapping("/lang/google/page")
    @ResponseBody
    ResponseWrap listByPage(@Validated @RequestBody GoogleLangPageDTO dto);
}
