package cn.acheng1314.device.service;

import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.device.dto.AddDeviceLogDTO;
import cn.acheng1314.device.dto.DelDeviceLogDTO;
import cn.acheng1314.device.dto.DeviceLogPageDTO;
import cn.acheng1314.device.entity.DeviceLog;
import com.baomidou.mybatisplus.extension.service.IService;

public interface IDeviceLogService extends IService<DeviceLog> {

    ResponseWrap add(AddDeviceLogDTO dto);

    ResponseWrap delDeviceLog(DelDeviceLogDTO dto);

    ResponseWrap<PageVo<DeviceLog>> findPage(DeviceLogPageDTO dto);
}
