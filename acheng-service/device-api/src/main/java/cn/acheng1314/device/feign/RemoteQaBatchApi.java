package cn.acheng1314.device.feign;

import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.device.dto.QaBatchPageDTO;
import cn.acheng1314.device.vo.QaBatchPageVO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * QA批次管理
 */
@FeignClient(contextId = "remoteQaBatchApi", value = "acheng-device")
public interface RemoteQaBatchApi {

    /**
     * 分页查询
     *
     * @param dto
     * @return
     */
    @PostMapping("/qa/batch/page")
    ResponseWrap<PageVo<QaBatchPageVO>> page(@Validated @RequestBody QaBatchPageDTO dto);

    /**
     * 删除设备，以及设备批次
     *
     * @param id
     * @return
     */
    @GetMapping("/qa/batch/del/{id}")
    ResponseWrap<Void> del(@PathVariable("id") String id);
}
