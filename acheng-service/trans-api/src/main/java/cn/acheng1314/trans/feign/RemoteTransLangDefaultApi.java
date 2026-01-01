package cn.acheng1314.trans.feign;

import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.trans.dto.*;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseBody;

@FeignClient(contextId = "remoteLangDefaultApi", value = "acheng-trans")
public interface RemoteTransLangDefaultApi {

    @PostMapping("/lang/default/add")
    @ResponseBody
    ResponseWrap add(@Validated @RequestBody TransLangDefaultDTO dto);

    @PostMapping("/lang/default/update")
    @ResponseBody
    ResponseWrap update(@Validated @RequestBody UpdateTransLangDefaultDTO dto);

    @PostMapping("/lang/default/del")
    @ResponseBody
    ResponseWrap del(@Validated @RequestBody DelTransLangDefaultDTO dto);

    @PostMapping("/lang/default/page")
    @ResponseBody
    ResponseWrap listByPage(@Validated @RequestBody LangDefaultPageDTO dto);

    @PostMapping("/lang/default/getByfromIdAndToId")
    @ResponseBody
    ResponseWrap getByfromIdAndToId(@Validated @RequestBody GetTransLangDefaultDTO dto);
}
