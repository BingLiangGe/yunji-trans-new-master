package cn.acheng1314.trans.feign;

import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.trans.dto.DelTransLangDTO;
import cn.acheng1314.trans.dto.LangPageDTO;
import cn.acheng1314.trans.dto.TransLangDTO;
import cn.acheng1314.trans.dto.UpdateTransLangDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseBody;

@FeignClient(contextId = "remoteLangService", value = "acheng-trans")
interface RemoteLangApi {

    @PostMapping("/lang/add")
    @ResponseBody
    ResponseWrap add(@Validated @RequestBody TransLangDTO dto);

    @PostMapping("/lang/update")
    @ResponseBody
    ResponseWrap update(@Validated @RequestBody UpdateTransLangDTO dto);

    @PostMapping("/lang/del")
    @ResponseBody
    ResponseWrap del(@Validated @RequestBody DelTransLangDTO dto);

    @PostMapping("/lang/page")
    @ResponseBody
    ResponseWrap listByPage(@Validated @RequestBody LangPageDTO dto);

}
