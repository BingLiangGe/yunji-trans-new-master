package cn.acheng1314.trans.feign;

import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.trans.dto.*;
import cn.acheng1314.trans.entity.TransProperty;
import cn.acheng1314.trans.vo.TransPropertyVO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

/**
 * 服务
 * @author yunji01
 */
@FeignClient(contextId = "remotePropertyApi", value = "acheng-trans")
public interface RemotePropertyApi {

    @PostMapping("/trans/property/add")
    ResponseWrap<String> add(@Validated @RequestBody TransPropertyDTO dto);

    @PostMapping("/trans/property/update")
    ResponseWrap<String> update(@Validated @RequestBody TransPropertyDTO dto);

    @PostMapping("/trans/property/del")
    ResponseWrap<String> del(@Validated @RequestBody DelTransPropertyDTO dto);

    @PostMapping("/trans/property/page")
    ResponseWrap<PageVo<TransPropertyVO>> listByPage(@Validated @RequestBody TransPropertyPageDTO dto);

    @PostMapping("/trans/property/getField")
    ResponseWrap<List<String>> getField(@Validated @RequestBody GetTransPropertyDTO dto);

    @PostMapping("/trans/property/getById")
    ResponseWrap<TransProperty> getById(@Validated @RequestBody GetTransPropertyDTO dto);

}
