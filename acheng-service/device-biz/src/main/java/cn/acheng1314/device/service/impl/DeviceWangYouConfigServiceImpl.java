package cn.acheng1314.device.service.impl;

import cn.acheng1314.device.entity.DeviceWangYouConfig;
import cn.acheng1314.device.mapper.DeviceWangYouConfigMapper;
import cn.acheng1314.device.service.IDeviceWangYouConfigService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

@Service("deviceWangYouDeviceConfigService")
public class DeviceWangYouConfigServiceImpl extends ServiceImpl<DeviceWangYouConfigMapper, DeviceWangYouConfig> implements IDeviceWangYouConfigService {
}
