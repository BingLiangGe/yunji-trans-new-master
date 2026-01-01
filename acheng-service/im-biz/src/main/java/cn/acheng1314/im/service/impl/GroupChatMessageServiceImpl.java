package cn.acheng1314.im.service.impl;

import cn.acheng1314.im.entity.GroupChatMessage;
import cn.acheng1314.im.mapper.GroupChatMessageMapper;
import cn.acheng1314.im.service.IGroupChatMessageService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

/**
 * @author fangjiawen
 * @date 2021/1/4 14:58
 * @Description:
 */
@Service
public class GroupChatMessageServiceImpl extends ServiceImpl<GroupChatMessageMapper, GroupChatMessage> implements IGroupChatMessageService {
}
