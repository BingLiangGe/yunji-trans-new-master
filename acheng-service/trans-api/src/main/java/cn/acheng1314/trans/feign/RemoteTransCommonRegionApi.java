package cn.acheng1314.trans.feign;

import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.trans.dto.TransCommonSystemDTO;
import cn.acheng1314.trans.tag.*;
import lombok.SneakyThrows;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(value = "acheng-trans", contextId = "remoteTransCommonRegionApi")
public interface RemoteTransCommonRegionApi {

    @PostMapping("/trans/common/region/list")
    ResponseWrap list(@Validated(Query.class) @RequestBody TransCommonSystemDTO dto);

    @PostMapping("/trans/common/region/page")
    ResponseWrap page(@Validated(PageQuery.class) @RequestBody TransCommonSystemDTO dto);

    @SneakyThrows
    @PostMapping("/trans/common/region/update")
    ResponseWrap update(@Validated(Update.class) @RequestBody TransCommonSystemDTO dto);

    @SneakyThrows
    @PostMapping("/trans/common/region/add")
    ResponseWrap add(@Validated(Add.class) @RequestBody TransCommonSystemDTO dto);

    @SneakyThrows
    @PostMapping("/trans/common/region/del")
    ResponseWrap del(@Validated(Delete.class) @RequestBody TransCommonSystemDTO dto);
}
