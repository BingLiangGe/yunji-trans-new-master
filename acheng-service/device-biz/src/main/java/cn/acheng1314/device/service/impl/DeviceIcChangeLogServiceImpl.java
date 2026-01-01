package cn.acheng1314.device.service.impl;

import cn.acheng1314.device.entity.DeviceIcChangeLog;
import cn.acheng1314.device.mapper.DeviceIcChangeLogMapper;
import cn.acheng1314.device.service.IDeviceIcChangeLogService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

@Service("deviceIcChangeLogService")
public class DeviceIcChangeLogServiceImpl extends ServiceImpl<DeviceIcChangeLogMapper, DeviceIcChangeLog> implements IDeviceIcChangeLogService {
}
