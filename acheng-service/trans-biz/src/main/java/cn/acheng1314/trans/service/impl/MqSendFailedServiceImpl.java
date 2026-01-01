package cn.acheng1314.trans.service.impl;

import cn.acheng1314.trans.entity.MqSendFailed;
import cn.acheng1314.trans.mapper.MqSendFailedMapper;
import cn.acheng1314.trans.service.IMqSendFailedService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

@Service
public class MqSendFailedServiceImpl extends ServiceImpl<MqSendFailedMapper, MqSendFailed> implements IMqSendFailedService {
}
