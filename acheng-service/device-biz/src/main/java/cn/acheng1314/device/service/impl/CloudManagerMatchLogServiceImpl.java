package cn.acheng1314.device.service.impl;

import cn.acheng1314.device.entity.CloudManagerMatchLog;
import cn.acheng1314.device.mapper.CloudManagerMatchLogMapper;
import cn.acheng1314.device.service.ICloudManagerMatchLogService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

@Service("cloudManagerMatchLog")
public class CloudManagerMatchLogServiceImpl extends ServiceImpl<CloudManagerMatchLogMapper, CloudManagerMatchLog> implements ICloudManagerMatchLogService {

}
