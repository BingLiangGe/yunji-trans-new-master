package cn.acheng1314.trans.feign;

import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.trans.dto.DelTransLangDTO;
import cn.acheng1314.trans.dto.LangPageDTO;
import cn.acheng1314.trans.dto.TransLangDTO;
import cn.acheng1314.trans.dto.UpdateTransLangDTO;
import cn.acheng1314.trans.entity.TransLang;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.List;

@FeignClient(contextId = "remoteLangApi", value = "acheng-trans")
public interface RemoteTransLangApi {

    @PostMapping("/lang/add")
    @ResponseBody
    ResponseWrap<Boolean> add(@Validated @RequestBody TransLangDTO dto);

    @PostMapping("/lang/update")
    @ResponseBody
    ResponseWrap<Boolean> update(@Validated @RequestBody UpdateTransLangDTO dto);

    @PostMapping("/lang/del")
    @ResponseBody
    ResponseWrap<Boolean> del(@Validated @RequestBody DelTransLangDTO dto);

    @PostMapping("/lang/page")
    @ResponseBody
    ResponseWrap<PageVo<TransLang>> listByPage(@Validated @RequestBody LangPageDTO dto);

    @GetMapping("/lang/getAll")
    @ResponseBody
    ResponseWrap<List<TransLang>> getAll();
}
