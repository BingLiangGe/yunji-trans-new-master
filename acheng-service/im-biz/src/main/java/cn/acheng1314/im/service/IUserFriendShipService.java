package cn.acheng1314.im.service;

import cn.acheng1314.im.entity.UserFriendShip;
import com.baomidou.mybatisplus.extension.service.IService;

public interface IUserFriendShipService extends IService<UserFriendShip> {

    /**
     * 检测两个id是否为好友关系
     *
     * @param userId   用户id
     * @param friendId 好友用户id
     * @return
     */
    Boolean checkFriend(String userId, String friendId);


    /**
     * 获取两个用户的好友关系
     *
     * @param userId   用户id
     * @param friendId 好友用户id
     * @return
     */
    UserFriendShip getShip(String userId, String friendId);
}
