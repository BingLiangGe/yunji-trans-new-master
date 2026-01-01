package cn.acheng1314.im.controller;

import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.im.dto.CancelFriendDTO;
import cn.acheng1314.im.entity.UserFriendShip;
import cn.acheng1314.im.handler.ship.FriendShipHandler;
import cn.acheng1314.im.service.IUserFriendShipService;
import cn.acheng1314.im.vo.UserFriendShipListVO;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 用户好友控制器
 */
@RestController
@RequestMapping("userFriendShip")
public class UserFriendShipController {

    @Autowired
    private FriendShipHandler friendShipHandler;

    @Autowired
    private IUserFriendShipService userFriendShipService;

    /**
     * 获取好友列表
     *
     * @param userId 用户id
     * @return
     */
    @GetMapping("/friendList/{userId}")
    public ResponseWrap<List<UserFriendShipListVO>> friendList(@PathVariable("userId") String userId) {
        return ResponseWrap.<List<UserFriendShipListVO>>instance().wrap(friendShipHandler.friendList(userId), "查询成功");
    }

    /**
     * 删除好友
     *
     * @param dto 用户id
     * @return
     */
    @GetMapping("/delFriend")
    public ResponseWrap<Void> delFriend(@RequestBody CancelFriendDTO dto) {
        UserFriendShip one = userFriendShipService.getOne(Wrappers.<UserFriendShip>lambdaQuery()
                .eq(UserFriendShip::getUserId, dto.getUserId())
                .eq(UserFriendShip::getFriendId, dto.getFriendId()));
        if (null == one) return ResponseWrap.<Void>instance().notFound("群聊信息不存在");
        friendShipHandler.delFriend(dto, one);
        return ResponseWrap.<Void>instance().ok();
    }

}
