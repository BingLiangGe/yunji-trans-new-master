package cn.acheng1314.device.controller;

import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.device.dto.AddDeviceLogDTO;
import cn.acheng1314.device.dto.DelDeviceLogDTO;
import cn.acheng1314.device.dto.DeviceLogPageDTO;
import cn.acheng1314.device.entity.DeviceLog;
import cn.acheng1314.device.service.IDeviceLogService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.util.CollectionUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


@Api("设备日志相关处理接口")
@RestController
@RequestMapping("/deviceLog")
public class DeviceLogController {

    @Autowired
    private IDeviceLogService deviceLogService;

    @PostMapping("/add")
    @ApiOperation(value = "添加设备日志")
    public ResponseWrap add(@Validated @RequestBody AddDeviceLogDTO dto) {
        return deviceLogService.add(dto);
    }

    @PostMapping("/del")
    @ApiOperation(value = "删除设备日志")
    public ResponseWrap del(@Validated @RequestBody DelDeviceLogDTO dto) {
        if (CollectionUtils.isEmpty(dto.getLogIds())) {
            return ResponseWrap.instance().initHttpCode(HttpStatus.BAD_REQUEST, "删除设备日志失败，删除设备日志应有ID！");
        }
        return deviceLogService.delDeviceLog(dto);
    }

    @PostMapping("/page")
    @ApiOperation(value = "分页查询设备日志")
    public ResponseWrap<PageVo<DeviceLog>> page(@Validated @RequestBody DeviceLogPageDTO dto) {
        return deviceLogService.findPage(dto);
    }
}
