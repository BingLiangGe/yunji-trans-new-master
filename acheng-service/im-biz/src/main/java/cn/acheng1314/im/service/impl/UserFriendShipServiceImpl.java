package cn.acheng1314.im.service.impl;

import cn.acheng1314.im.entity.UserFriendShip;
import cn.acheng1314.im.mapper.UserFriendShipMapper;
import cn.acheng1314.im.service.IUserFriendShipService;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

/**
 * @author fangjiawen
 * @date 2021/1/4 15:11
 * @Description:
 */
@Service
public class UserFriendShipServiceImpl extends ServiceImpl<UserFriendShipMapper, UserFriendShip> implements IUserFriendShipService {

    @Override
    public Boolean checkFriend(String userId, String friendId) {
        return null != getShip(userId, friendId);
    }

    @Override
    public UserFriendShip getShip(String userId, String friendId) {
        return this.getOne(Wrappers.<UserFriendShip>lambdaQuery().eq(UserFriendShip::getUserId, userId).eq(UserFriendShip::getFriendId, friendId));
    }
}
