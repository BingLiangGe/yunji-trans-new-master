package cn.acheng1314.admin.controller;

import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.device.dto.QaFactoryCreateDTO;
import cn.acheng1314.device.dto.QaFactoryPageDTO;
import cn.acheng1314.device.dto.QaFactoryUpdateDTO;
import cn.acheng1314.device.entity.QaFactory;
import cn.acheng1314.device.feign.RemoteQaFactoryApi;
import cn.acheng1314.device.vo.QaFactoryListVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/qa/factory")
public class QaFactoryController {

    @Autowired
    private RemoteQaFactoryApi remoteQaFactoryApi;

    /**
     * 分页查询
     *
     * @param dto
     * @return
     */
    @PostMapping("/page")
    public ResponseWrap<PageVo<QaFactory>> page(@Validated @RequestBody QaFactoryPageDTO dto) {
        return remoteQaFactoryApi.page(dto);
    }

    /**
     * 查询工厂列表(下拉框列表)
     *
     * @return
     */
    @GetMapping("/list")
    public ResponseWrap<List<QaFactoryListVO>> page() {
        return remoteQaFactoryApi.list();
    }


    /**
     * 创建工厂
     *
     * @param dto
     * @return
     */
    @PostMapping("/create")
    public ResponseWrap<Void> create(@Validated @RequestBody QaFactoryCreateDTO dto) {
        return remoteQaFactoryApi.create(dto);
    }


    /**
     * 修改工厂信息
     *
     * @param dto
     * @return
     */
    @PostMapping("/update")
    public ResponseWrap<Void> update(@Validated @RequestBody QaFactoryUpdateDTO dto) {
        return remoteQaFactoryApi.update(dto);
    }

    /**
     * 删除工厂
     *
     * @param factoryId 工厂id
     * @return
     */
    @GetMapping("/del/{factoryId}")
    public ResponseWrap<Void> del(@PathVariable("factoryId") String factoryId) {
        return remoteQaFactoryApi.del(factoryId);
    }
}
