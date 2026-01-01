package cn.acheng1314.im.service.impl;

import cn.acheng1314.im.entity.EventOfflineMessage;
import cn.acheng1314.im.mapper.EventOfflineMessageMapper;
import cn.acheng1314.im.service.IEventOfflineMessageService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

/**
 * @author fangjiawen
 * @date 2021/1/4 15:32
 * @Description:
 */
@Service
public class EventOfflineMessageServiceImpl extends ServiceImpl<EventOfflineMessageMapper, EventOfflineMessage> implements IEventOfflineMessageService {
}
