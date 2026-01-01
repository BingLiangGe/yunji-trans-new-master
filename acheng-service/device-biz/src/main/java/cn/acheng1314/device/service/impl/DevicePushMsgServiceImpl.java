package cn.acheng1314.device.service.impl;

import cn.acheng1314.device.entity.DevicePushMsg;
import cn.acheng1314.device.mapper.DevicePushMsgMapper;
import cn.acheng1314.device.service.IDevicePushMsgService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

@Service("devicePushMsgService")
public class DevicePushMsgServiceImpl extends ServiceImpl<DevicePushMsgMapper, DevicePushMsg> implements IDevicePushMsgService {
}
