package cn.acheng1314.im.service.impl;

import cn.acheng1314.im.entity.FriendChatMessage;
import cn.acheng1314.im.mapper.FriendChatMessageMapper;
import cn.acheng1314.im.service.IFriendChatMessageService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

/**
 * @author fangjiawen
 * @date 2021/1/4 14:46
 * @Description:
 */
@Service
public class FriendChatMessageServiceImpl extends ServiceImpl<FriendChatMessageMapper, FriendChatMessage> implements IFriendChatMessageService {
}
