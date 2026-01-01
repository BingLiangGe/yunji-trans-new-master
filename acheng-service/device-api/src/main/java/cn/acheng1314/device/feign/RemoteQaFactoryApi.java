package cn.acheng1314.device.feign;

import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.device.dto.QaFactoryCreateDTO;
import cn.acheng1314.device.dto.QaFactoryPageDTO;
import cn.acheng1314.device.dto.QaFactoryUpdateDTO;
import cn.acheng1314.device.entity.QaFactory;
import cn.acheng1314.device.vo.QaFactoryListVO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * qa工厂管理
 */
@FeignClient(contextId = "remoteQaFactoryApi", value = "acheng-device")
public interface RemoteQaFactoryApi {

    @PostMapping("/qa/factory/page")
    ResponseWrap<PageVo<QaFactory>> page(@Validated @RequestBody QaFactoryPageDTO dto);

    @GetMapping("/qa/factory/list")
    ResponseWrap<List<QaFactoryListVO>> list();

    @PostMapping("/qa/factory/create")
    ResponseWrap<Void> create(@Validated @RequestBody QaFactoryCreateDTO dto);

    @PostMapping("/qa/factory/update")
    ResponseWrap<Void> update(@Validated @RequestBody QaFactoryUpdateDTO dto);

    @GetMapping("/qa/factory/del/{factoryId}")
    ResponseWrap<Void> del(@PathVariable("factoryId") String factoryId);

    @GetMapping("/qa/factory/check/{factoryId}")
    ResponseWrap<Void> check(@PathVariable("factoryId") String factoryId);
}
