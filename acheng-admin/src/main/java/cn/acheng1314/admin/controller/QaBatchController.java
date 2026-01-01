package cn.acheng1314.admin.controller;

import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.device.dto.QaBatchPageDTO;
import cn.acheng1314.device.feign.RemoteQaBatchApi;
import cn.acheng1314.device.vo.QaBatchPageVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/qa/batch")
public class QaBatchController {

    @Autowired
    private RemoteQaBatchApi qaBatchApi;

    /**
     * 分页查询
     *
     * @param dto
     * @return
     */
    @PostMapping("/page")
    public ResponseWrap<PageVo<QaBatchPageVO>> page(@Validated @RequestBody QaBatchPageDTO dto) {
        return qaBatchApi.page(dto);
    }

    /**
     * 删除批次，包括批次下的设备
     *
     * @param id
     * @return
     */
    @GetMapping("/del/{id}")
    public ResponseWrap<Void> del(@PathVariable("id") String id) {
        return qaBatchApi.del(id);
    }
}
