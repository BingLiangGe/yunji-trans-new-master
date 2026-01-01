package cn.acheng1314.trans.feign;

import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.trans.dto.*;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseBody;

/**
 * Alefen语言服务
 */
@FeignClient(contextId = "remoteAlefenLangService", value = "acheng-trans")
public interface RemoteAlefenLangApi {
    @PostMapping("/lang/alefen/add")
    @ResponseBody
    ResponseWrap add(@Validated @RequestBody TransLangAlefenDTO dto);

    @PostMapping("/lang/alefen/update")
    @ResponseBody
    ResponseWrap update(@Validated @RequestBody UpdateTransLangAlefenDTO dto);

    @PostMapping("/lang/alefen/del")
    @ResponseBody
    ResponseWrap del(@Validated @RequestBody DelAlefenLangDTO dto);

    @PostMapping("/lang/alefen/page")
    @ResponseBody
    ResponseWrap listByPage(@Validated @RequestBody AlefenLangPageDTO dto);
}
