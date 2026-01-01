package cn.acheng1314.device.controller;

import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.device.dto.*;
import cn.acheng1314.device.entity.DeviceType;
import cn.acheng1314.device.service.IDeviceTypeService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.util.CollectionUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@Api(description = "设备类型相关处理接口")
@RestController
@RequestMapping("/deviceType")
public class DeviceTypeController {

    @Autowired
    private IDeviceTypeService deviceTypeService;

    @PostMapping("/page")
    @ApiOperation(value = "设备类型列表")
    public ResponseWrap<PageVo<DeviceType>> list(@Validated @RequestBody DeviceTypeListDTO dto) {
        return deviceTypeService.getListByPage(dto);
    }

    @PostMapping("/add")
    @ApiOperation(value = "添加设备类型")
    public ResponseWrap<Boolean> add(@Validated @RequestBody DeviceTypeDTO dto) {
        if (null != dto.getId()) {
            return ResponseWrap.<Boolean>instance().initHttpCode(HttpStatus.BAD_REQUEST, "添加设备类型失败，添加设备类型不应有ID！");
        }
        return deviceTypeService.add(dto);
    }

    @PostMapping("/update")
    @ApiOperation(value = "修改设备类型")
    public ResponseWrap<Boolean> update(@Validated @RequestBody DeviceTypeDTO dto) {
        if (null == dto.getId()) {
            return ResponseWrap.<Boolean>instance().initHttpCode(HttpStatus.BAD_REQUEST, "修改设备类型失败，修改设备类型应有ID！");
        }
        return deviceTypeService.updateDeviceType(dto);
    }

    @PostMapping("/del")
    @ApiOperation(value = "删除设备类型，支持批量删除")
    public ResponseWrap<Boolean> del(@Validated @RequestBody DelDeviceTypeDTO dto) {
        if (CollectionUtils.isEmpty(dto.getIds())) {
            return ResponseWrap.<Boolean>instance().initHttpCode(HttpStatus.BAD_REQUEST, "删除设备类型失败，删除设备类型应有ID！");
        }
        return deviceTypeService.delDeviceType(dto);
    }

    @PostMapping("/getDeviceTypeByTag")
    @ApiOperation(value = "根据tag查找设备类型")
    public ResponseWrap<DeviceType> getDeviceTypeByTag(@Validated @RequestBody DoDeviceTypeDTO dto) {
        return deviceTypeService.getDeviceTypeByTag(dto);
    }

    @GetMapping("/getAllList")
    @ApiOperation(value = "查询所有设备类型列表")
    public ResponseWrap<List<DeviceType>> getAllList() {
        return ResponseWrap.<List<DeviceType>>instance().wrap(deviceTypeService.list(), "查询所有设备类型列表成功");
    }

    @PostMapping("/getDeviceTypeByTypeIds")
    @ApiOperation(value = "根据类型id查询所有类型数据")
    public ResponseWrap<List<DeviceType>> getDeviceTypeByTypeIds(@Validated @RequestBody GetDeviceTypeDTO dto) {
        if (CollectionUtils.isEmpty(dto.getIds())) {
            return ResponseWrap.<List<DeviceType>>instance().initHttpCode(HttpStatus.BAD_REQUEST, "设备类型id为空！");
        }
        return deviceTypeService.getDeviceTypeByTypeIds(dto);
    }

    @GetMapping("/getTypeByTypeId/{deviceTypeId}")
    @ApiOperation(value = "根据类型id查询类型信息")
    public ResponseWrap<DeviceType> getTypeByTypeId(@PathVariable("deviceTypeId") Integer deviceTypeId) {
        DeviceType deviceType = deviceTypeService.getById(deviceTypeId);
        return ResponseWrap.<DeviceType>instance().ok(deviceType, "查询成功！");
    }

}
