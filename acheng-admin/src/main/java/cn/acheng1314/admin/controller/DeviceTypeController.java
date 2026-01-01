package cn.acheng1314.admin.controller;

import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.device.dto.DelDeviceTypeDTO;
import cn.acheng1314.device.dto.DeviceTypeDTO;
import cn.acheng1314.device.dto.DeviceTypeListDTO;
import cn.acheng1314.device.entity.DeviceType;
import cn.acheng1314.device.feign.RemoteDeviceTypeApi;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Api(description = "设备类型相关处理接口")
@RestController
@RequestMapping("/deviceType")
@AllArgsConstructor
public class DeviceTypeController {

    private final RemoteDeviceTypeApi remoteDeviceTypeApi;

    @PostMapping("/page")
    @ApiOperation(value = "设备类型列表")
    public ResponseWrap<PageVo<DeviceType>> list(@Validated @RequestBody DeviceTypeListDTO dto) {
        return remoteDeviceTypeApi.page(dto);
    }

    @PostMapping("/add")
    @ApiOperation(value = "添加设备类型")
    public ResponseWrap<Boolean> add(@Validated @RequestBody DeviceTypeDTO dto) {
        return remoteDeviceTypeApi.add(dto);
    }

    @PostMapping("/update")
    @ApiOperation(value = "修改设备类型")
    public ResponseWrap<Boolean> update(@Validated @RequestBody DeviceTypeDTO dto) {
        return remoteDeviceTypeApi.update(dto);
    }

    @PostMapping("/del")
    @ApiOperation(value = "删除设备类型，支持批量删除")
    public ResponseWrap<Boolean> del(@Validated @RequestBody DelDeviceTypeDTO dto) {
        return remoteDeviceTypeApi.del(dto);
    }

    @GetMapping("/getAllList")
    @ApiOperation(value = "查询所有设备类型列表")
    public ResponseWrap<List<DeviceType>> allList() {
        return remoteDeviceTypeApi.getAllList();
    }
}
