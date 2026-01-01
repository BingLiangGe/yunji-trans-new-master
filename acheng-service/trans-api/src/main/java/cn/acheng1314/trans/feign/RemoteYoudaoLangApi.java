package cn.acheng1314.trans.feign;

import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.trans.dto.DelYoudaoLangDTO;
import cn.acheng1314.trans.dto.TransLangYoudaoDTO;
import cn.acheng1314.trans.dto.UpdateTransLangYoudaoDTO;
import cn.acheng1314.trans.dto.YoudaoLangPageDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseBody;

/**
 * 有道语言服务
 */
@FeignClient(contextId = "remoteYoudaoLangService", value = "acheng-trans")
public interface RemoteYoudaoLangApi {
    @PostMapping("/lang/youdao/add")
    @ResponseBody
    ResponseWrap add(@Validated @RequestBody TransLangYoudaoDTO dto);

    @PostMapping("/lang/youdao/update")
    @ResponseBody
    ResponseWrap update(@Validated @RequestBody UpdateTransLangYoudaoDTO dto);

    @PostMapping("/lang/youdao/del")
    @ResponseBody
    ResponseWrap del(@Validated @RequestBody DelYoudaoLangDTO dto);

    @PostMapping("/lang/youdao/page")
    @ResponseBody
    ResponseWrap listByPage(@Validated @RequestBody YoudaoLangPageDTO dto);
}
