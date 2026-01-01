package cn.acheng1314.trans.feign;

import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.trans.dto.TransCommonSystemDTO;
import cn.acheng1314.trans.tag.PageQuery;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 *
 */
@FeignClient(value = "acheng-trans", contextId = "remoteTransCommonSystemApi")
public interface RemoteTransCommonSystemApi {

    @PostMapping("/trans/common/system/page")
    ResponseWrap page(@RequestBody @Validated(PageQuery.class) TransCommonSystemDTO dto);

    @PostMapping("/trans/common/system/add")
    ResponseWrap add(TransCommonSystemDTO dto);

    @PostMapping("/trans/common/system/edit")
    ResponseWrap edit(TransCommonSystemDTO dto);

    @PostMapping("/trans/common/system/del")
    ResponseWrap delete(TransCommonSystemDTO dto);
}
