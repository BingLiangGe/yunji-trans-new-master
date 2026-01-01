package cn.acheng1314.trans.feign;

import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.trans.dto.*;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseBody;

/**
 * 百度语言服务
 */
@FeignClient(contextId = "remoteBaiduLangService", value = "acheng-trans")
public interface RemoteBaiduLangApi {
    @PostMapping("/lang/baidu/add")
    @ResponseBody
    ResponseWrap add(@Validated @RequestBody TransLangBaiduDTO dto);

    @PostMapping("/lang/baidu/update")
    @ResponseBody
    ResponseWrap update(@Validated @RequestBody UpdateTransLangBaiduDTO dto);

    @PostMapping("/lang/baidu/del")
    @ResponseBody
    ResponseWrap del(@Validated @RequestBody DelBaiduLangDTO dto);

    @PostMapping("/lang/baidu/page")
    @ResponseBody
    ResponseWrap listByPage(@Validated @RequestBody BaiduLangPageDTO dto);
}
