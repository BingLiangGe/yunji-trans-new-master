package cn.acheng1314.device.service.impl;


import cn.acheng1314.device.entity.DeviceImRegister;
import cn.acheng1314.device.mapper.DeviceImRegMapper;
import cn.acheng1314.device.service.IDeviceImRegisterService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

@Service
public class DeviceImRegisterServiceImpl extends ServiceImpl<DeviceImRegMapper, DeviceImRegister> implements IDeviceImRegisterService {
}
