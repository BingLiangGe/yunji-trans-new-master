package cn.acheng1314.admin.controller;

import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.device.dto.QaDeviceTypeAddDTO;
import cn.acheng1314.device.dto.QaDeviceTypePageDTO;
import cn.acheng1314.device.dto.QaDeviceTypeUpdateDTO;
import cn.acheng1314.device.feign.RemoteQaDeviceTypeApi;
import cn.acheng1314.device.vo.QaDeviceTypeListVO;
import cn.acheng1314.device.vo.QaDeviceTypePageVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/qa/device-type")
public class QaDeviceTypeController {

    @Autowired
    private RemoteQaDeviceTypeApi qaDeviceTypeApi;

    /**
     * 分页查询
     *
     * @param dto
     * @return
     */
    @PostMapping("/page")
    public ResponseWrap<PageVo<QaDeviceTypePageVO>> page(@Validated @RequestBody QaDeviceTypePageDTO dto) {
        return qaDeviceTypeApi.page(dto);
    }

    /**
     * 创建设备类型
     *
     * @param dto
     * @return
     */
    @PostMapping("/create")
    public ResponseWrap<Void> create(@Validated @RequestBody QaDeviceTypeAddDTO dto) {
        return qaDeviceTypeApi.create(dto);
    }

    /**
     * 修改设备类型
     *
     * @param dto
     * @return
     */
    @PostMapping("/update")
    public ResponseWrap<Void> create(@Validated @RequestBody QaDeviceTypeUpdateDTO dto) {
        return qaDeviceTypeApi.update(dto);
    }

    /**
     * 删除设备类型
     *
     * @param deviceTypeId
     * @return
     */
    @GetMapping("/del/{deviceTypeId}")
    public ResponseWrap<Void> del(@PathVariable("deviceTypeId") String deviceTypeId) {
        return qaDeviceTypeApi.del(deviceTypeId);
    }

    /**
     * 获取设备类型列表
     *
     * @return
     */
    @GetMapping("/list")
    public ResponseWrap<List<QaDeviceTypeListVO>> list() {
        return qaDeviceTypeApi.list();
    }
}
