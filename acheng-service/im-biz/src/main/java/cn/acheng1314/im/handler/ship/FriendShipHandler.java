package cn.acheng1314.im.handler.ship;

import acheng1314.cn.exceptions.NotFoundException;
import cn.acheng1314.im.dto.CancelFriendDTO;
import cn.acheng1314.im.dto.UserFriendDTO;
import cn.acheng1314.im.entity.UserExtInfo;
import cn.acheng1314.im.entity.UserFriendShip;
import cn.acheng1314.im.entity.UserInfo;
import cn.acheng1314.im.enums.FriendStatusEnum;
import cn.acheng1314.im.handler.user.UserOnlineHandler;
import cn.acheng1314.im.service.IUserExtInfoService;
import cn.acheng1314.im.service.IUserFriendShipService;
import cn.acheng1314.im.vo.UserFriendShipListVO;
import cn.acheng1314.im.vo.UserInfoFriendVO;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 好友关系相关处理器
 */
@Service
public class FriendShipHandler {

    @Autowired
    private IUserExtInfoService userExtInfoService;

    @Autowired
    private IUserFriendShipService userFriendShipService;

    @Autowired
    private UserOnlineHandler userOnlineHandler;

    /**
     * 根据账号查询用户信息
     *
     * @param dto
     * @return
     */
    public UserInfoFriendVO getUserFriendInfo(UserFriendDTO dto, UserInfo userInfo, UserExtInfo userExt) {
        UserFriendShip fiend = userFriendShipService.getShip(dto.getUserId(), userInfo.getId());
        return UserInfoFriendVO.builder().userId(userInfo.getId())
                .userAccount(userInfo.getAccount())
                .userName(userInfo.getName())
                .headPicUrl(userExt.getHeadPicUrl())
                .nickName(userInfo.getNickName())
                .isOnline(userOnlineHandler.getUserStatus(userInfo.getId()))
                .signature(userExt.getSignature())
                .gender(userInfo.getGender())
                .isFriend(null == fiend ? Boolean.FALSE : Boolean.TRUE)
                .status(null != fiend ? fiend.getStatus() : null)
                .build();
    }


    /**
     * 查询好友列表
     *
     * @param userId 用户id
     * @return
     */
    public List<UserFriendShipListVO> friendList(String userId) {
        //好友列表
        List<UserFriendShip> list = userFriendShipService.list(Wrappers.<UserFriendShip>lambdaQuery().eq(UserFriendShip::getUserId, userId));
        if (CollectionUtils.isEmpty(list))
            return new ArrayList<>();
        List<String> friendList = list.stream().map(UserFriendShip::getFriendId).collect(Collectors.toList());
        //好友扩展信息
        List<UserExtInfo> extInfoList = userExtInfoService.list(Wrappers.<UserExtInfo>lambdaQuery().in(UserExtInfo::getUserId, friendList));
        Map<String, UserExtInfo> collect = extInfoList.stream().collect(Collectors.toMap(UserExtInfo::getUserId, userExtInfo -> userExtInfo));
        //封装返回数据
        return list.stream().map(friend -> {
            UserFriendShip userFriendShip = JSONObject.parseObject(JSONObject.toJSONString(friend), UserFriendShip.class);
            UserFriendShipListVO vo = new UserFriendShipListVO();
            vo.setUserId(userFriendShip.getFriendId());
            vo.setNickName(userFriendShip.getNickName());
            UserExtInfo userExtInfo = collect.get(userFriendShip.getFriendId());
            if (null == userExtInfo) return vo;
            vo.setHeadPicUrl(userExtInfo.getHeadPicUrl());
            vo.setLastOnlineTime(userExtInfo.getLastOnlineTime());
            return vo;
        }).collect(Collectors.toList());
    }

    /**
     * 删除 拉黑 好友
     *
     * @param dto
     * @param friendShip
     */
    public void delFriend(CancelFriendDTO dto, UserFriendShip friendShip) {
        List<UserFriendShip> list = userFriendShipService.list(Wrappers.<UserFriendShip>lambdaQuery()
                .eq(UserFriendShip::getUserPairingCode, friendShip.getUserPairingCode()));
        Map<String, UserFriendShip> collect = list.stream()
                .collect(Collectors.toMap(UserFriendShip::getUserId, friend -> friend));
        UserFriendShip userFriendShip = collect.get(dto.getFriendId());
        if (null == userFriendShip)
            throw new NotFoundException("好友关系异常");
        //删除好友
        if (dto.getType())
            if (userFriendShip.getStatus() == FriendStatusEnum.DELETE.getStatus()) {
                userFriendShipService.remove(Wrappers.<UserFriendShip>lambdaQuery()
                        .eq(UserFriendShip::getUserPairingCode, friendShip.getUserPairingCode()));
            } else {
                userFriendShipService.update(Wrappers.<UserFriendShip>lambdaUpdate()
                        .set(UserFriendShip::getStatus, FriendStatusEnum.DELETE.getStatus())
                        .eq(UserFriendShip::getUserId, dto.getUserId()));
            }
        //拉黑好友
        if (!dto.getType())
            userFriendShipService.update(Wrappers.<UserFriendShip>lambdaUpdate()
                    .set(UserFriendShip::getStatus, Boolean.FALSE)
                    .eq(UserFriendShip::getUserPairingCode, friendShip.getUserPairingCode()));
    }
}
