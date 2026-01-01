package cn.acheng1314.device.feign;

import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.device.dto.*;
import cn.acheng1314.device.entity.DeviceType;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 设备服务
 */
@FeignClient(contextId = "remoteDeviceTypeApi", value = "acheng-device")
public interface RemoteDeviceTypeApi {

    @PostMapping("/deviceType/page")
    ResponseWrap<PageVo<DeviceType>> page(@Validated @RequestBody DeviceTypeListDTO dto);

    @PostMapping("/deviceType/add")
    ResponseWrap<Boolean> add(@Validated @RequestBody DeviceTypeDTO dto);

    @PostMapping("/deviceType/update")
    ResponseWrap<Boolean> update(@Validated @RequestBody DeviceTypeDTO dto);

    @PostMapping("/deviceType/del")
    ResponseWrap<Boolean> del(@Validated @RequestBody DelDeviceTypeDTO dto);

    /**
     * 根据tag查找设备类型
     * @param dto
     * @return
     */
    @PostMapping("/deviceType/getDeviceTypeByTag")
    @ResponseBody
    ResponseWrap<DeviceType> getDeviceTypeByTag(@Validated @RequestBody DoDeviceTypeDTO dto);

    /**
     * 查询所有设备类型列表
     * @return
     */
    @GetMapping("/deviceType/getAllList")
    @ResponseBody
    ResponseWrap<List<DeviceType>> getAllList();

    @PostMapping("/deviceType/getDeviceTypeByTypeIds")
    @ResponseBody
    ResponseWrap<List<DeviceType>> getDeviceTypeByTypeIds(@Validated @RequestBody GetDeviceTypeDTO dto);

    @GetMapping("/deviceType/getTypeByTypeId/{deviceTypeId}")
    @ApiOperation(value = "根据类型id查询类型信息")
    ResponseWrap<DeviceType> getTypeByTypeId(@PathVariable("deviceTypeId") Integer deviceTypeId);
}
