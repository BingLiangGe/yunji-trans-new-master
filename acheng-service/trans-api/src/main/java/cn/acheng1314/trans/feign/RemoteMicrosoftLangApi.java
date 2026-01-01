package cn.acheng1314.trans.feign;

import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.trans.dto.*;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseBody;

/**
 * 微软语言服务
 */
@FeignClient(contextId = "remoteMicrosoftLangService", value = "acheng-trans")
public interface RemoteMicrosoftLangApi {
    @PostMapping("/lang/microsoft/add")
    @ResponseBody
    ResponseWrap add(@Validated @RequestBody TransLangMicrosoftDTO dto);

    @PostMapping("/lang/microsoft/update")
    @ResponseBody
    ResponseWrap update(@Validated @RequestBody UpdateTransLangMicrosoftDTO dto);

    @PostMapping("/lang/microsoft/del")
    @ResponseBody
    ResponseWrap del(@Validated @RequestBody DelMicrosoftLangDTO dto);

    @PostMapping("/lang/microsoft/page")
    @ResponseBody
    ResponseWrap listByPage(@Validated @RequestBody MicrosoftLangPageDTO dto);
}
